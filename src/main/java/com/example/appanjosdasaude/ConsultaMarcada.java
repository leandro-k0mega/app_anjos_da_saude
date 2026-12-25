package com.example.appanjosdasaude;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.firestore.FirebaseFirestore;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class ConsultaMarcada extends AppCompatActivity {

    private TextView txtStatus;
    private Button btnConfirmar;
    private FirebaseFirestore db;
    private String consultaId;
    private Button btnCancelar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_consulta_marcada);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        db = FirebaseFirestore.getInstance();

        SharedPreferences prefs = getSharedPreferences("AnjosPrefs", MODE_PRIVATE);

        ImageButton btnVoltar = findViewById(R.id.btnVoltar);
        TextView txtDataSelecionada = findViewById(R.id.textView2);
        TextView txtHora = findViewById(R.id.txtHora);
        txtStatus = findViewById(R.id.txtStatus);
        TextView txtHorarioChegada = findViewById(R.id.txtHorarioChegada);
        TextView txtEspecialidade = findViewById(R.id.txtEspecialidade);
        TextView txtProfissional = findViewById(R.id.txtProfissional);
        TextView txtLocal = findViewById(R.id.txtLocal);
        TextView txtObs = findViewById(R.id.txtObs);
        btnConfirmar = findViewById(R.id.btnConfirmar);
        btnCancelar = findViewById(R.id.btnCancelar);

        btnVoltar.setOnClickListener(v -> finish());

        String idIntent = getIntent().getStringExtra("CONSULTA_ID");
        consultaId = (idIntent != null && !idIntent.isEmpty())
                ? idIntent
                : prefs.getString("consulta_id", "");

        String dataSalva = prefs.getString("consulta_data", "");
        String dataIntent = getIntent().getStringExtra("DATA_SELECIONADA");
        String dataExibir = !dataSalva.isEmpty() ? dataSalva : (dataIntent != null ? dataIntent : "Data não informada");

        String horario = prefs.getString("consulta_horario", "Não informado");
        String especialidade = prefs.getString("consulta_especialidade", "Não informada");
        String tipoAtendimento = prefs.getString("consulta_tipo", "Não informado");
        String obs = prefs.getString("consulta_obs", "");
        String profissional = prefs.getString("consulta_profissional", "Dra Karina Cristina Gabriel");

        txtDataSelecionada.setText(dataExibir);
        txtHora.setText(horario);
        txtHorarioChegada.setText("Horário de chegada: " + calcularChegada15MinAntes(horario));
        txtEspecialidade.setText("Especialidade: " + especialidade);
        txtProfissional.setText("Profissional: " + profissional);
        txtLocal.setText("Tipo de atendimento: " + tipoAtendimento);
        txtObs.setText(obs.isEmpty() ? "Observações: Nenhuma" : "Observações: " + obs);

        String status = MinhasConsultas.verificarEAtualizarStatus(prefs);
        if (status.isEmpty()) {
            status = "Pendente";
        }
        atualizarVisualStatus(status);

        if (consultaId != null && !consultaId.isEmpty()) {
            db.collection("consultas").document(consultaId).get()
                    .addOnSuccessListener(doc -> {
                        if (doc.exists()) {
                            String dataDoc = doc.getString("data");
                            String horarioDoc = doc.getString("horario");
                            String espDoc = doc.getString("especialidade");
                            String profDoc = doc.getString("profissional");
                            String tipoDoc = doc.getString("tipo");
                            String obsDoc = doc.getString("observacoes");
                            String statusDoc = doc.getString("status");

                            if (dataDoc != null) txtDataSelecionada.setText(dataDoc);
                            if (horarioDoc != null) {
                                txtHora.setText(horarioDoc);
                                txtHorarioChegada.setText("Horário de chegada: " + calcularChegada15MinAntes(horarioDoc));
                            }
                            if (espDoc != null) txtEspecialidade.setText("Especialidade: " + espDoc);
                            if (profDoc != null) txtProfissional.setText("Profissional: " + profDoc);
                            if (tipoDoc != null) txtLocal.setText("Tipo de atendimento: " + tipoDoc);
                            txtObs.setText((obsDoc == null || obsDoc.isEmpty())
                                    ? "Observações: Nenhuma"
                                    : "Observações: " + obsDoc);

                            if (statusDoc != null && !"Concluída".equals(statusDoc) && !"Cancelada".equals(statusDoc)
                                    && dataDoc != null && horarioDoc != null) {
                                try {
                                    SimpleDateFormat formato = new SimpleDateFormat(
                                            "d 'de' MMMM 'de' yyyy HH:mm",
                                            new Locale("pt", "BR")
                                    );
                                    Date dataConsulta = formato.parse(dataDoc + " " + horarioDoc);
                                    if (dataConsulta != null) {
                                        Calendar cal = Calendar.getInstance();
                                        cal.setTime(dataConsulta);
                                        cal.add(Calendar.MINUTE, 40);
                                        if (new Date().after(cal.getTime())) {
                                            statusDoc = "Concluída";
                                            db.collection("consultas").document(consultaId).update("status", "Concluída");
                                        }
                                    }
                                } catch (ParseException e) {
                                    e.printStackTrace();
                                }
                            }

                            if (statusDoc != null) {
                                prefs.edit().putString("consulta_status", statusDoc).apply();
                                atualizarVisualStatus(statusDoc);
                            }
                        }
                    });
        }

        btnConfirmar.setOnClickListener(v -> {
            btnConfirmar.setEnabled(false);

            if (consultaId != null && !consultaId.isEmpty()) {
                db.collection("consultas").document(consultaId)
                        .update("status", "Agendado")
                        .addOnSuccessListener(unused -> {
                            prefs.edit().putString("consulta_status", "Agendado").apply();
                            atualizarVisualStatus("Agendado");
                            Toast.makeText(this, "Presença confirmada!", Toast.LENGTH_SHORT).show();
                        })
                        .addOnFailureListener(e -> {
                            btnConfirmar.setEnabled(true);
                            Toast.makeText(this, "Erro ao confirmar: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        });
            } else {
                prefs.edit().putString("consulta_status", "Agendado").apply();
                atualizarVisualStatus("Agendado");
                Toast.makeText(this, "Presença confirmada!", Toast.LENGTH_SHORT).show();
            }
        });

        btnCancelar.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Cancelar consulta")
                    .setMessage("Tem certeza que deseja cancelar esta consulta?")
                    .setPositiveButton("Sim, cancelar", (dialog, which) -> {
                        if (consultaId != null && !consultaId.isEmpty()) {
                            db.collection("consultas").document(consultaId)
                                    .update("status", "Cancelada")
                                    .addOnSuccessListener(unused -> {
                                        AgendadorNotificacao.cancelarLembrete(this, consultaId);
                                        prefs.edit()
                                                .putBoolean("tem_consulta", false)
                                                .putString("consulta_status", "Cancelada")
                                                .remove("consulta_id")
                                                .remove("consulta_data")
                                                .remove("consulta_horario")
                                                .remove("consulta_especialidade")
                                                .remove("consulta_tipo")
                                                .remove("consulta_obs")
                                                .remove("consulta_forma_pagamento")
                                                .remove("consulta_status_pagamento")
                                                .apply();

                                        Toast.makeText(this, "Consulta cancelada e horário liberado!", Toast.LENGTH_SHORT).show();
                                        finish();
                                    })
                                    .addOnFailureListener(e -> {
                                        Toast.makeText(this, "Erro ao cancelar: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                                    });
                        } else {
                            prefs.edit()
                                    .putBoolean("tem_consulta", false)
                                    .putString("consulta_status", "Cancelada")
                                    .remove("consulta_id")
                                    .remove("consulta_data")
                                    .remove("consulta_horario")
                                    .remove("consulta_especialidade")
                                    .remove("consulta_tipo")
                                    .remove("consulta_obs")
                                    .remove("consulta_forma_pagamento")
                                    .remove("consulta_status_pagamento")
                                    .apply();

                            Toast.makeText(this, "Consulta cancelada!", Toast.LENGTH_SHORT).show();
                            finish();
                        }
                    })
                    .setNegativeButton("Não", null)
                    .show();
        });
    }

    private void atualizarVisualStatus(String status) {
        txtStatus.setText(status);

        switch (status) {
            case "Agendado":
                txtStatus.setTextColor(android.graphics.Color.parseColor("#2E7D32"));
                btnConfirmar.setVisibility(View.GONE);
                btnCancelar.setVisibility(View.VISIBLE);
                break;

            case "Concluída":
                txtStatus.setTextColor(android.graphics.Color.parseColor("#455A64"));
                btnConfirmar.setVisibility(View.GONE);
                btnCancelar.setVisibility(View.GONE);
                break;

            case "Cancelada":
                txtStatus.setTextColor(android.graphics.Color.parseColor("#C62828"));
                btnConfirmar.setVisibility(View.GONE);
                btnCancelar.setVisibility(View.GONE);
                break;

            case "Pendente":
            default:
                txtStatus.setTextColor(android.graphics.Color.parseColor("#B8860B"));
                btnConfirmar.setVisibility(View.VISIBLE);
                btnCancelar.setVisibility(View.VISIBLE);
                break;
        }
    }

    private String calcularChegada15MinAntes(String horario) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("HH:mm", Locale.getDefault());
            Date date = sdf.parse(horario);
            if (date != null) {
                Calendar cal = Calendar.getInstance();
                cal.setTime(date);
                cal.add(Calendar.MINUTE, -15);
                return sdf.format(cal.getTime());
            }
        } catch (ParseException e) {
            e.printStackTrace();
        }
        return "15 min antes";
    }
}