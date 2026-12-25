package com.example.appanjosdasaude;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class NovaConsulta extends AppCompatActivity {

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_nova_consulta);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        SharedPreferences prefs = getSharedPreferences("AnjosPrefs", MODE_PRIVATE);

        ImageButton btnVoltar = findViewById(R.id.btnVoltarAgendar);
        TextView txtData = findViewById(R.id.txtDataAgendamento);
        AutoCompleteTextView dropEspecialidade = findViewById(R.id.dropdownEspecialidade);
        AutoCompleteTextView dropTipo = findViewById(R.id.dropdownTipoAtendimento);
        AutoCompleteTextView dropHorario = findViewById(R.id.dropdownHorario);
        TextInputEditText edtObservacoes = findViewById(R.id.edtObservacoes);
        Button btnConfirmar = findViewById(R.id.btnConfirmarAgendamento);
        Button btnCancelar = findViewById(R.id.btnCancelarAgendamento);

        String dataRecebida = getIntent().getStringExtra("DATA_SELECIONADA");
        if (dataRecebida != null && !dataRecebida.isEmpty()) {
            txtData.setText(dataRecebida);
        } else {
            txtData.setText("Nenhuma data recebida");
        }

        String dataAtual = txtData.getText().toString().trim();

        String[] especialidades = {
                "Clínica Geral"
        };
        dropEspecialidade.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, especialidades));
        dropEspecialidade.setText("Clínica Geral", false);

        String[] tiposAtendimento = {
                "Primeira consulta",
                "Avaliação de exames"
        };
        dropTipo.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, tiposAtendimento));

        boolean isSabado = false;
        if (dataRecebida != null && !dataRecebida.isEmpty()) {
            try {
                SimpleDateFormat formato = new SimpleDateFormat(
                        "d 'de' MMMM 'de' yyyy",
                        new Locale("pt", "BR")
                );
                Date dataObj = formato.parse(dataRecebida);
                if (dataObj != null) {
                    Calendar cal = Calendar.getInstance();
                    cal.setTime(dataObj);
                    if (cal.get(Calendar.DAY_OF_WEEK) == Calendar.SATURDAY) {
                        isSabado = true;
                    }
                }
            } catch (ParseException e) {
                e.printStackTrace();
            }
        }

        String[] todosHorarios;
        if (isSabado) {
            todosHorarios = new String[]{
                    "08:00", "08:30", "09:00", "09:30",
                    "10:00", "10:30", "11:00", "11:30",
                    "13:00", "13:30", "14:00"
            };
        } else {
            todosHorarios = new String[]{
                    "18:30", "19:00", "19:30", "20:00", "20:30", "21:00",
                    "21:30", "22:00"
            };
        }

        db.collection("consultas")
                .whereEqualTo("data", dataAtual)
                .get()
                .addOnSuccessListener(query -> {
                    Set<String> ocupados = new HashSet<>();
                    for (DocumentSnapshot doc : query.getDocuments()) {
                        String status = doc.getString("status");
                        String h = doc.getString("horario");
                        if (h != null && !"Cancelada".equals(status)) {
                            ocupados.add(h);
                        }
                    }

                    List<String> horariosDisponiveis = new ArrayList<>();
                    for (String h : todosHorarios) {
                        if (!ocupados.contains(h)) {
                            horariosDisponiveis.add(h);
                        }
                    }

                    if (horariosDisponiveis.isEmpty()) {
                        Toast.makeText(this, "Não há horários disponíveis para esta data.", Toast.LENGTH_LONG).show();
                    }

                    dropHorario.setAdapter(new ArrayAdapter<>(
                            this,
                            android.R.layout.simple_dropdown_item_1line,
                            horariosDisponiveis
                    ));
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Erro ao carregar horários: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });

        btnVoltar.setOnClickListener(v -> finish());
        btnCancelar.setOnClickListener(v -> finish());

        btnConfirmar.setOnClickListener(v -> {
            String data = txtData.getText().toString().trim();
            String especialidade = dropEspecialidade.getText().toString().trim();
            String tipo = dropTipo.getText().toString().trim();
            String horario = dropHorario.getText().toString().trim();
            String observacoes = edtObservacoes.getText() != null ? edtObservacoes.getText().toString().trim() : "";

            if (especialidade.isEmpty() || tipo.isEmpty() || horario.isEmpty()) {
                Toast.makeText(this, "Selecione especialidade, tipo e horário", Toast.LENGTH_SHORT).show();
                return;
            }

            FirebaseUser user = mAuth.getCurrentUser();
            if (user == null) {
                Toast.makeText(this, "Faça login para agendar uma consulta.", Toast.LENGTH_SHORT).show();
                return;
            }

            btnConfirmar.setEnabled(false);

            String pacienteId = user.getUid();
            String pacienteNome = prefs.getString("nome_usuario", "Paciente");

            Map<String, Object> consulta = new HashMap<>();
            consulta.put("pacienteId", pacienteId);
            consulta.put("pacienteNome", pacienteNome);
            consulta.put("data", data);
            consulta.put("horario", horario);
            consulta.put("especialidade", especialidade);
            consulta.put("tipo", tipo);
            consulta.put("isRetorno", false);
            consulta.put("observacoes", observacoes);
            consulta.put("profissional", "Dra Karina Cristina Gabriel");
            consulta.put("status", "Pendente");
            consulta.put("valor", 250.0);
            consulta.put("criadoEm", FieldValue.serverTimestamp());

            if ("Primeira consulta".equals(tipo)) {
                db.collection("consultas")
                        .whereEqualTo("pacienteId", pacienteId)
                        .whereEqualTo("tipo", "Primeira consulta")
                        .get()
                        .addOnSuccessListener(query -> {
                            boolean temPrimeiraAtiva = false;
                            Date agora = new Date();
                            SimpleDateFormat formato = new SimpleDateFormat(
                                    "d 'de' MMMM 'de' yyyy HH:mm",
                                    new Locale("pt", "BR")
                            );

                            for (DocumentSnapshot doc : query.getDocuments()) {
                                String status = doc.getString("status");
                                if ("Cancelada".equals(status) || "Concluída".equals(status)) {
                                    continue;
                                }

                                String dataDoc = doc.getString("data") != null ? doc.getString("data") : "";
                                String horarioDoc = doc.getString("horario") != null ? doc.getString("horario") : "23:59";
                                try {
                                    Date dataConsulta = formato.parse(dataDoc + " " + horarioDoc);
                                    if (dataConsulta != null) {
                                        Calendar cal = Calendar.getInstance();
                                        cal.setTime(dataConsulta);
                                        cal.add(Calendar.MINUTE, 40);
                                        Date dataConclusao = cal.getTime();

                                        if (agora.after(dataConclusao)) {
                                            doc.getReference().update("status", "Concluída");
                                            continue;
                                        }
                                    }
                                } catch (ParseException e) {
                                    e.printStackTrace();
                                }

                                temPrimeiraAtiva = true;
                                break;
                            }

                            if (temPrimeiraAtiva) {
                                btnConfirmar.setEnabled(true);
                                Toast.makeText(this,
                                        "Você já possui uma Primeira consulta agendada. Aguarde a data passar ou cancele-a para marcar outra.",
                                        Toast.LENGTH_LONG).show();
                                return;
                            }

                            verificarHorarioESalvar(data, horario, especialidade, tipo, observacoes, pacienteId, pacienteNome, prefs, btnConfirmar);
                        })
                        .addOnFailureListener(e -> {
                            btnConfirmar.setEnabled(true);
                            Toast.makeText(this, "Erro ao verificar consultas anteriores: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        });
            } else {
                verificarHorarioESalvar(data, horario, especialidade, tipo, observacoes, pacienteId, pacienteNome, prefs, btnConfirmar);
            }

            db.collection("consultas")
                    .whereEqualTo("data", data)
                    .whereEqualTo("horario", horario)
                    .get()
                    .addOnSuccessListener(query -> {
                        boolean horarioOcupado = false;
                        for (DocumentSnapshot doc : query.getDocuments()) {
                            String status = doc.getString("status");
                            if (!"Cancelada".equals(status)) {
                                horarioOcupado = true;
                                break;
                            }
                        }

                        if (horarioOcupado) {
                            btnConfirmar.setEnabled(true);
                            Toast.makeText(this, "Esse horário acabou de ser agendado por outra pessoa. Escolha outro.", Toast.LENGTH_LONG).show();
                            return;
                        }

                        db.collection("consultas")
                                .add(consulta)
                                .addOnSuccessListener(documentReference -> {
                                    String consultaId = documentReference.getId();

                                    AgendadorNotificacao.agendarLembrete(this, consultaId, data, horario);

                                    prefs.edit()
                                            .putBoolean("tem_consulta", true)
                                            .putString("consulta_id", consultaId)
                                            .putString("consulta_data", data)
                                            .putString("consulta_especialidade", especialidade)
                                            .putString("consulta_tipo", tipo)
                                            .putString("consulta_horario", horario)
                                            .putString("consulta_obs", observacoes)
                                            .putString("consulta_profissional", "Dra Karina Cristina Gabriel")
                                            .putString("consulta_status", "Pendente")
                                            .apply();

                                    Toast.makeText(this, "Salvo com sucesso. Vamos para o pagamento!", Toast.LENGTH_SHORT).show();

                                    Intent intent = new Intent(NovaConsulta.this, Pagamento.class);
                                    startActivity(intent);
                                    finish();
                                })
                                .addOnFailureListener(e -> {
                                    btnConfirmar.setEnabled(true);
                                    Toast.makeText(this, "Erro ao agendar: " + e.getMessage(), Toast.LENGTH_LONG).show();
                                });
                    });
        });
    }

    private void verificarHorarioESalvar(String data, String horario, String especialidade,
                                         String tipo, String observacoes, String pacienteId,
                                         String pacienteNome, SharedPreferences prefs,
                                         Button btnConfirmar) {
        db.collection("consultas")
                .whereEqualTo("data", data)
                .whereEqualTo("horario", horario)
                .get()
                .addOnSuccessListener(query -> {
                    boolean horarioOcupado = false;
                    for (DocumentSnapshot doc : query.getDocuments()) {
                        String status = doc.getString("status");
                        if (!"Cancelada".equals(status)) {
                            horarioOcupado = true;
                            break;
                        }
                    }

                    if (horarioOcupado) {
                        btnConfirmar.setEnabled(true);
                        Toast.makeText(this, "Esse horário acabou de ser agendado por outra pessoa. Escolha outro.", Toast.LENGTH_LONG).show();
                        return;
                    }

                    Map<String, Object> consulta = new HashMap<>();
                    consulta.put("pacienteId", pacienteId);
                    consulta.put("pacienteNome", pacienteNome);
                    consulta.put("data", data);
                    consulta.put("horario", horario);
                    consulta.put("especialidade", especialidade);
                    consulta.put("tipo", tipo);
                    consulta.put("isRetorno", false);
                    consulta.put("observacoes", observacoes);
                    consulta.put("profissional", "Dra Karina Cristina Gabriel");
                    consulta.put("status", "Pendente");
                    consulta.put("valor", 250.0);
                    consulta.put("criadoEm", FieldValue.serverTimestamp());

                    db.collection("consultas")
                            .add(consulta)
                            .addOnSuccessListener(documentReference -> {
                                String consultaId = documentReference.getId();

                                prefs.edit()
                                        .putBoolean("tem_consulta", true)
                                        .putString("consulta_id", consultaId)
                                        .putString("consulta_data", data)
                                        .putString("consulta_especialidade", especialidade)
                                        .putString("consulta_tipo", tipo)
                                        .putString("consulta_horario", horario)
                                        .putString("consulta_obs", observacoes)
                                        .putString("consulta_profissional", "Dra Karina Cristina Gabriel")
                                        .putString("consulta_status", "Pendente")
                                        .apply();

                                Toast.makeText(this, "Salvo com sucesso. Vamos para o pagamento!", Toast.LENGTH_SHORT).show();

                                Intent intent = new Intent(NovaConsulta.this, Pagamento.class);
                                startActivity(intent);
                                finish();
                            })
                            .addOnFailureListener(e -> {
                                btnConfirmar.setEnabled(true);
                                Toast.makeText(this, "Erro ao agendar: " + e.getMessage(), Toast.LENGTH_LONG).show();
                            });
                })
                .addOnFailureListener(e -> {
                    btnConfirmar.setEnabled(true);
                    Toast.makeText(this, "Erro ao verificar disponibilidade: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}