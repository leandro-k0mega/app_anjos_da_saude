package com.example.appanjosdasaude;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CalendarView;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class AdminAgenda extends AppCompatActivity {

    private FirebaseFirestore db;
    private TextView txtDataSelecionadaAdmin;
    private TextView txtSemConsultasAdmin;
    private LinearLayout containerAdminAgenda;
    private String dataAtualStr;

    private final SimpleDateFormat formatoData = new SimpleDateFormat("d 'de' MMMM 'de' yyyy", new Locale("pt", "BR"));

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_admin_agenda);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        db = FirebaseFirestore.getInstance();

        ImageButton btnVoltar = findViewById(R.id.btnVoltarAdminAgenda);
        CalendarView calendarView = findViewById(R.id.calendarAdminAgenda);
        txtDataSelecionadaAdmin = findViewById(R.id.txtDataSelecionadaAdmin);
        txtSemConsultasAdmin = findViewById(R.id.txtSemConsultasAdmin);
        containerAdminAgenda = findViewById(R.id.containerAdminAgenda);

        btnVoltar.setOnClickListener(v -> finish());

        dataAtualStr = formatoData.format(new Date());
        txtDataSelecionadaAdmin.setText("Consultas de " + dataAtualStr);

        calendarView.setOnDateChangeListener((view, year, month, dayOfMonth) -> {
            Calendar cal = Calendar.getInstance();
            cal.set(year, month, dayOfMonth);
            dataAtualStr = formatoData.format(cal.getTime());
            txtDataSelecionadaAdmin.setText("Consultas de " + dataAtualStr);
            carregarConsultasDaData(dataAtualStr);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (dataAtualStr != null) {
            carregarConsultasDaData(dataAtualStr);
        }
    }

    private void carregarConsultasDaData(String dataStr) {
        db.collection("consultas")
                .whereEqualTo("data", dataStr)
                .get()
                .addOnSuccessListener(query -> {
                    containerAdminAgenda.removeAllViews();

                    if (query.isEmpty()) {
                        txtSemConsultasAdmin.setVisibility(View.VISIBLE);
                        return;
                    }

                    txtSemConsultasAdmin.setVisibility(View.GONE);

                    for (DocumentSnapshot doc : query.getDocuments()) {
                        String docId = doc.getId();
                        String pacienteNome = doc.getString("pacienteNome") != null ? doc.getString("pacienteNome") : "Paciente";
                        String horario = doc.getString("horario") != null ? doc.getString("horario") : "";
                        String tipo = doc.getString("tipo") != null ? doc.getString("tipo") : "Consulta";
                        String status = doc.getString("status") != null ? doc.getString("status") : "Pendente";
                        Boolean isRetorno = doc.getBoolean("isRetorno");

                        View itemView = getLayoutInflater().inflate(R.layout.activity_item_consulta, containerAdminAgenda, false);

                        TextView txtEspecialidade = itemView.findViewById(R.id.txtTipoItem);
                        TextView txtStatusItem = itemView.findViewById(R.id.txtStatusItem);
                        TextView txtDataHoraItem = itemView.findViewById(R.id.txtDataHoraItem);
                        Button btnDetalhes = itemView.findViewById(R.id.btnDetalhesItem);

                        String tituloCard = pacienteNome + (Boolean.TRUE.equals(isRetorno) ? " (Retorno)" : "");
                        txtEspecialidade.setText(tituloCard);
                        txtDataHoraItem.setText(horario + " • " + tipo);

                        txtStatusItem.setText(status);
                        switch (status) {
                            case "Agendado":
                                txtStatusItem.setTextColor(Color.parseColor("#2E7D32"));
                                break;
                            case "Concluída":
                                txtStatusItem.setTextColor(Color.parseColor("#455A64"));
                                break;
                            case "Cancelada":
                                txtStatusItem.setTextColor(Color.parseColor("#C62828"));
                                break;
                            case "Pendente":
                            default:
                                txtStatusItem.setTextColor(Color.parseColor("#B8860B"));
                                break;
                        }

                        btnDetalhes.setOnClickListener(v -> {
                            Intent intent = new Intent(AdminAgenda.this, ConsultaMarcada.class);
                            intent.putExtra("CONSULTA_ID", docId);
                            intent.putExtra("DATA_SELECIONADA", dataStr);
                            startActivity(intent);
                        });

                        containerAdminAgenda.addView(itemView);
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Erro ao carregar agenda: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                );
    }
}