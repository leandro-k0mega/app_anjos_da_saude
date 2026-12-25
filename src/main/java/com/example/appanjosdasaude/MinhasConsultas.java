package com.example.appanjosdasaude;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class MinhasConsultas extends AppCompatActivity {

    private LinearLayout layoutSemConsultas;
    private LinearLayout containerConsultas;
    private View scrollConsultas;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_minhas_consultas);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        scrollConsultas = findViewById(R.id.scrollConsultas);
        containerConsultas = findViewById(R.id.containerConsultas);
        layoutSemConsultas = findViewById(R.id.layoutSemConsultas);
        ImageButton btnVoltar = findViewById(R.id.btnVoltarConsultas);

        btnVoltar.setOnClickListener(v -> finish());
    }

    @Override
    protected void onResume() {
        super.onResume();
        atualizarTelaConsultas();
    }

    private void atualizarTelaConsultas() {
        SharedPreferences prefs = getSharedPreferences("AnjosPrefs", MODE_PRIVATE);
        FirebaseUser user = mAuth.getCurrentUser();

        if (user == null) {
            exibirFallbackLocal(prefs);
            return;
        }

        db.collection("consultas")
                .whereEqualTo("pacienteId", user.getUid())
                .get()
                .addOnSuccessListener(query -> {
                    containerConsultas.removeAllViews();

                    if (query.isEmpty()) {
                        scrollConsultas.setVisibility(View.GONE);
                        layoutSemConsultas.setVisibility(View.VISIBLE);
                        return;
                    }

                    for (DocumentSnapshot doc : query.getDocuments()) {
                        String docId = doc.getId();
                        String data = doc.getString("data") != null ? doc.getString("data") : "";
                        String horario = doc.getString("horario") != null ? doc.getString("horario") : "";
                        String especialidade = doc.getString("especialidade") != null ? doc.getString("especialidade") : "Clínica Geral";
                        String status = doc.getString("status") != null ? doc.getString("status") : "Pendente";
                        Boolean isRetorno = doc.getBoolean("isRetorno");

                        status = verificarEAtualizarStatusFirestore(docId, data, horario, status);

                        adicionarCardConsulta(docId, data, horario, especialidade, status, Boolean.TRUE.equals(isRetorno));
                    }

                    scrollConsultas.setVisibility(View.VISIBLE);
                    layoutSemConsultas.setVisibility(View.GONE);
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Erro ao carregar consultas: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    exibirFallbackLocal(prefs);
                });
    }

    private void exibirFallbackLocal(SharedPreferences prefs) {
        containerConsultas.removeAllViews();
        boolean temConsulta = prefs.getBoolean("tem_consulta", false);

        if (temConsulta) {
            String docId = prefs.getString("consulta_id", "");
            String status = verificarEAtualizarStatus(prefs);
            String data = prefs.getString("consulta_data", "");
            String horario = prefs.getString("consulta_horario", "");
            String especialidade = prefs.getString("consulta_especialidade", "Clínica Geral");

            adicionarCardConsulta(docId, data, horario, especialidade, status, false);

            scrollConsultas.setVisibility(View.VISIBLE);
            layoutSemConsultas.setVisibility(View.GONE);
        } else {
            scrollConsultas.setVisibility(View.GONE);
            layoutSemConsultas.setVisibility(View.VISIBLE);
        }
    }

    private void adicionarCardConsulta(String docId, String data, String horario,
                                       String especialidade, String status, boolean isRetorno) {
        View itemView = getLayoutInflater().inflate(R.layout.activity_item_consulta, containerConsultas, false);

        TextView txtEspecialidade = itemView.findViewById(R.id.txtTipoItem);
        TextView txtStatusItem = itemView.findViewById(R.id.txtStatusItem);
        TextView txtDataHoraItem = itemView.findViewById(R.id.txtDataHoraItem);
        Button btnDetalhes = itemView.findViewById(R.id.btnDetalhesItem);

        String textoDataHora = (!data.isEmpty() && !horario.isEmpty())
                ? data + " • " + horario
                : data;

        if (isRetorno) {
            textoDataHora += " (Retorno)";
        }

        txtEspecialidade.setText(especialidade);
        txtDataHoraItem.setText(textoDataHora);
        aplicarVisualStatus(txtStatusItem, status);

        btnDetalhes.setOnClickListener(v -> {
            Intent intent = new Intent(MinhasConsultas.this, ConsultaMarcada.class);
            intent.putExtra("DATA_SELECIONADA", data);
            if (docId != null && !docId.isEmpty()) {
                intent.putExtra("CONSULTA_ID", docId);
            }
            startActivity(intent);
        });

        containerConsultas.addView(itemView);
    }

    private void aplicarVisualStatus(TextView txtStatus, String status) {
        txtStatus.setText(status);

        switch (status) {
            case "Agendado":
                txtStatus.setTextColor(Color.parseColor("#2E7D32"));
                break;

            case "Concluída":
                txtStatus.setTextColor(Color.parseColor("#455A64"));
                break;

            case "Cancelada":
                txtStatus.setTextColor(Color.parseColor("#C62828"));
                break;

            case "Pendente":
            default:
                txtStatus.setTextColor(Color.parseColor("#B8860B"));
                break;
        }
    }

    private String verificarEAtualizarStatusFirestore(String docId, String dataStr, String horarioStr, String status) {
        if (!"Concluída".equals(status) && !"Cancelada".equals(status) && !dataStr.isEmpty()) {
            try {
                String dataCompleta = horarioStr.isEmpty() ? dataStr + " 23:59" : dataStr + " " + horarioStr;
                SimpleDateFormat formato = new SimpleDateFormat(
                        "d 'de' MMMM 'de' yyyy HH:mm",
                        new Locale("pt", "BR")
                );
                Date dataConsulta = formato.parse(dataCompleta);

                if (dataConsulta != null) {
                    Calendar cal = Calendar.getInstance();
                    cal.setTime(dataConsulta);
                    cal.add(Calendar.MINUTE, 40);
                    Date dataConclusao = cal.getTime();

                    Date agora = new Date();
                    if (agora.after(dataConclusao)) {
                        status = "Concluída";
                        db.collection("consultas").document(docId).update("status", status);
                    }
                }
            } catch (ParseException e) {
                e.printStackTrace();
            }
        }
        return status;
    }

    public static String verificarEAtualizarStatus(SharedPreferences prefs) {
        boolean temConsulta = prefs.getBoolean("tem_consulta", false);
        if (!temConsulta) return "";

        String status = prefs.getString("consulta_status", "Pendente");
        String dataStr = prefs.getString("consulta_data", "");
        String horarioStr = prefs.getString("consulta_horario", "");

        if (!status.equals("Concluída") && !status.equals("Cancelada") && !dataStr.isEmpty()) {
            try {
                String dataCompleta = horarioStr.isEmpty() ? dataStr + " 23:59" : dataStr + " " + horarioStr;
                SimpleDateFormat formato = new SimpleDateFormat(
                        "d 'de' MMMM 'de' yyyy HH:mm",
                        new Locale("pt", "BR")
                );
                Date dataConsulta = formato.parse(dataCompleta);

                if (dataConsulta != null) {
                    Calendar cal = Calendar.getInstance();
                    cal.setTime(dataConsulta);
                    cal.add(Calendar.MINUTE, 40);
                    Date dataConclusao = cal.getTime();

                    Date agora = new Date();
                    if (agora.after(dataConclusao)) {
                        status = "Concluída";
                        prefs.edit().putString("consulta_status", status).apply();
                    }
                }
            } catch (ParseException e) {
                e.printStackTrace();
            }
        }

        return status;
    }
}