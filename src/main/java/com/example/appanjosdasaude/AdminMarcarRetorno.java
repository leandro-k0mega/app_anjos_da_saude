package com.example.appanjosdasaude;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.CalendarView;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class AdminMarcarRetorno extends AppCompatActivity {

    private FirebaseFirestore db;
    private AutoCompleteTextView dropPaciente;
    private AutoCompleteTextView dropTipoConsulta;
    private AutoCompleteTextView dropHorario;
    private TextView txtDataRetorno;
    private TextInputEditText edtObsRetorno;

    private final List<String> nomesPacientes = new ArrayList<>();
    private final Map<String, String> mapaNomeParaUid = new HashMap<>();
    private String dataSelecionadaStr;
    private boolean isSabado = false;

    private final SimpleDateFormat formatoData = new SimpleDateFormat("d 'de' MMMM 'de' yyyy", new Locale("pt", "BR"));

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_admin_marcar_retorno);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        db = FirebaseFirestore.getInstance();

        ImageButton btnVoltar = findViewById(R.id.btnVoltarRetorno);
        dropPaciente = findViewById(R.id.dropdownPacienteRetorno);
        dropTipoConsulta = findViewById(R.id.dropdownTipoConsulta);
        CalendarView calendarView = findViewById(R.id.calendarRetorno);
        txtDataRetorno = findViewById(R.id.txtDataRetorno);
        dropHorario = findViewById(R.id.dropdownHorarioRetorno);
        edtObsRetorno = findViewById(R.id.edtObsRetorno);
        Button btnConfirmar = findViewById(R.id.btnConfirmarRetorno);

        btnVoltar.setOnClickListener(v -> finish());

        String[] tiposConsulta = {"Retorno", "Primeira consulta", "Mostrar exames"};
        ArrayAdapter<String> adapterTipos = new ArrayAdapter<>(
                this,
                android.R.layout.simple_dropdown_item_1line,
                tiposConsulta
        );
        dropTipoConsulta.setAdapter(adapterTipos);
        dropTipoConsulta.setText(tiposConsulta[0], false);

        carregarPacientes();

        Calendar calHoje = Calendar.getInstance();
        dataSelecionadaStr = formatoData.format(calHoje.getTime());
        isSabado = calHoje.get(Calendar.DAY_OF_WEEK) == Calendar.SATURDAY;
        txtDataRetorno.setText("Data selecionada: " + dataSelecionadaStr);
        carregarHorariosDisponiveis(dataSelecionadaStr, isSabado);

        calendarView.setOnDateChangeListener((view, year, month, dayOfMonth) -> {
            Calendar cal = Calendar.getInstance();
            cal.set(year, month, dayOfMonth);
            dataSelecionadaStr = formatoData.format(cal.getTime());
            isSabado = cal.get(Calendar.DAY_OF_WEEK) == Calendar.SATURDAY;
            txtDataRetorno.setText("Data selecionada: " + dataSelecionadaStr);
            dropHorario.setText("", false);
            carregarHorariosDisponiveis(dataSelecionadaStr, isSabado);
        });

        btnConfirmar.setOnClickListener(v -> {
            String pacienteNome = dropPaciente.getText().toString().trim();
            String tipo = dropTipoConsulta.getText().toString().trim();
            String horario = dropHorario.getText().toString().trim();
            String obs = edtObsRetorno.getText() != null ? edtObsRetorno.getText().toString().trim() : "";

            if (pacienteNome.isEmpty() || !mapaNomeParaUid.containsKey(pacienteNome)) {
                Toast.makeText(this, "Selecione um paciente válido.", Toast.LENGTH_SHORT).show();
                return;
            }
            if (tipo.isEmpty()) {
                Toast.makeText(this, "Selecione o tipo de consulta.", Toast.LENGTH_SHORT).show();
                return;
            }
            if (horario.isEmpty()) {
                Toast.makeText(this, "Selecione um horário disponível.", Toast.LENGTH_SHORT).show();
                return;
            }

            btnConfirmar.setEnabled(false);
            String pacienteId = mapaNomeParaUid.get(pacienteNome);
            boolean ehRetorno = "Retorno".equals(tipo);

            Map<String, Object> consulta = new HashMap<>();
            consulta.put("pacienteId", pacienteId);
            consulta.put("pacienteNome", pacienteNome);
            consulta.put("data", dataSelecionadaStr);
            consulta.put("horario", horario);
            consulta.put("especialidade", "Clínica Geral");
            consulta.put("tipo", tipo);
            consulta.put("isRetorno", ehRetorno);
            consulta.put("observacoes", obs);
            consulta.put("profissional", "Dra Karina Cristina Gabriel");
            consulta.put("status", "Agendado");
            consulta.put("valor", 0.0);
            consulta.put("criadoEm", FieldValue.serverTimestamp());

            db.collection("consultas")
                    .add(consulta)
                    .addOnSuccessListener(ref -> {
                        String consultaId = ref.getId();

                        Map<String, Object> avisoPaciente = new HashMap<>();
                        avisoPaciente.put("pacienteId", pacienteId);
                        avisoPaciente.put("consultaId", consultaId);
                        avisoPaciente.put("titulo", "Nova consulta agendada!");
                        avisoPaciente.put("mensagem", tipo + " marcado(a) para " + dataSelecionadaStr + " às " + horario + " com Dra Karina Cristina Gabriel.");
                        avisoPaciente.put("lida", false);
                        avisoPaciente.put("criadoEm", FieldValue.serverTimestamp());

                        db.collection("notificacoes_pendentes").add(avisoPaciente);

                        Toast.makeText(this, tipo + " agendado(a) para " + pacienteNome + "!", Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .addOnFailureListener(e -> {
                        btnConfirmar.setEnabled(true);
                        Toast.makeText(this, "Erro ao agendar: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
        });
    }

    private void carregarPacientes() {
        db.collection("usuarios")
                .whereEqualTo("role", "paciente")
                .get()
                .addOnSuccessListener(query -> {
                    nomesPacientes.clear();
                    mapaNomeParaUid.clear();
                    for (DocumentSnapshot doc : query.getDocuments()) {
                        String nome = doc.getString("nome");
                        if (nome != null && !nome.trim().isEmpty()) {
                            nomesPacientes.add(nome);
                            mapaNomeParaUid.put(nome, doc.getId());
                        }
                    }
                    dropPaciente.setAdapter(new ArrayAdapter<>(
                            this,
                            android.R.layout.simple_dropdown_item_1line,
                            nomesPacientes
                    ));
                });
    }

    private void carregarHorariosDisponiveis(String dataStr, boolean sabado) {
        String[] todosHorarios = sabado
                ? new String[]{"08:00", "08:30", "09:00", "09:30", "10:00", "10:30", "11:00", "11:30", "13:00", "13:30", "14:00"}
                : new String[]{"18:30", "19:00", "19:30", "20:00", "20:30", "21:00", "21:30", "22:00"};

        db.collection("consultas")
                .whereEqualTo("data", dataStr)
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

                    List<String> livres = new ArrayList<>();
                    for (String h : todosHorarios) {
                        if (!ocupados.contains(h)) {
                            livres.add(h);
                        }
                    }

                    dropHorario.setAdapter(new ArrayAdapter<>(
                            this,
                            android.R.layout.simple_dropdown_item_1line,
                            livres
                    ));

                    if (livres.isEmpty()) {
                        Toast.makeText(this, "Sem horários livres nesta data.", Toast.LENGTH_SHORT).show();
                    }
                });
    }
}