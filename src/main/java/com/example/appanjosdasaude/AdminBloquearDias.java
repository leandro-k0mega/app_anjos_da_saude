package com.example.appanjosdasaude;

import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.CalendarView;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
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
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class AdminBloquearDias extends AppCompatActivity {

    private FirebaseFirestore db;
    private TextView txtDataParaBloquear;
    private TextInputEditText edtMotivoBloqueio;
    private LinearLayout containerDiasBloqueados;
    private String dataSelecionadaStr;

    private final SimpleDateFormat formatoData = new SimpleDateFormat("d 'de' MMMM 'de' yyyy", new Locale("pt", "BR"));

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_admin_bloquear_dias);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        db = FirebaseFirestore.getInstance();

        ImageButton btnVoltar = findViewById(R.id.btnVoltarBloquearDias);
        CalendarView calendarView = findViewById(R.id.calendarBloquearDia);
        txtDataParaBloquear = findViewById(R.id.txtDataParaBloquear);
        edtMotivoBloqueio = findViewById(R.id.edtMotivoBloqueio);
        Button btnBloquearDia = findViewById(R.id.btnBloquearDia);
        containerDiasBloqueados = findViewById(R.id.containerDiasBloqueados);

        btnVoltar.setOnClickListener(v -> finish());

        dataSelecionadaStr = formatoData.format(new Date());
        txtDataParaBloquear.setText("Data selecionada: " + dataSelecionadaStr);

        calendarView.setOnDateChangeListener((view, year, month, dayOfMonth) -> {
            Calendar cal = Calendar.getInstance();
            cal.set(year, month, dayOfMonth);
            dataSelecionadaStr = formatoData.format(cal.getTime());
            txtDataParaBloquear.setText("Data selecionada: " + dataSelecionadaStr);
        });

        btnBloquearDia.setOnClickListener(v -> {
            String motivo = edtMotivoBloqueio.getText() != null
                    ? edtMotivoBloqueio.getText().toString().trim()
                    : "";
            if (motivo.isEmpty()) {
                motivo = "Sem atendimento";
            }

            Map<String, Object> bloqueio = new HashMap<>();
            bloqueio.put("data", dataSelecionadaStr);
            bloqueio.put("motivo", motivo);
            bloqueio.put("criadoEm", FieldValue.serverTimestamp());

            db.collection("dias_bloqueados")
                    .document(dataSelecionadaStr)
                    .set(bloqueio)
                    .addOnSuccessListener(unused -> {
                        edtMotivoBloqueio.setText("");
                        Toast.makeText(this, "Data bloqueada com sucesso!", Toast.LENGTH_SHORT).show();
                        carregarDiasBloqueados();
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(this, "Erro ao bloquear data: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                    );
        });

        carregarDiasBloqueados();
    }

    private void carregarDiasBloqueados() {
        db.collection("dias_bloqueados")
                .get()
                .addOnSuccessListener(query -> {
                    containerDiasBloqueados.removeAllViews();

                    if (query.isEmpty()) {
                        TextView vazio = new TextView(this);
                        vazio.setText("Nenhum dia bloqueado manualmente.");
                        containerDiasBloqueados.addView(vazio);
                        return;
                    }

                    for (DocumentSnapshot doc : query.getDocuments()) {
                        String data = doc.getString("data") != null ? doc.getString("data") : doc.getId();
                        String motivo = doc.getString("motivo") != null ? doc.getString("motivo") : "Sem atendimento";

                        LinearLayout linha = new LinearLayout(this);
                        linha.setOrientation(LinearLayout.HORIZONTAL);
                        linha.setGravity(Gravity.CENTER_VERTICAL);
                        linha.setPadding(0, 12, 0, 12);

                        TextView txtInfo = new TextView(this);
                        txtInfo.setText(data + " — " + motivo);
                        txtInfo.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

                        Button btnRemover = new Button(this);
                        btnRemover.setText("Liberar");
                        btnRemover.setOnClickListener(v -> new AlertDialog.Builder(this)
                                .setTitle("Liberar data")
                                .setMessage("Deseja remover o bloqueio de " + data + "?")
                                .setPositiveButton("Sim", (dialog, which) ->
                                        db.collection("dias_bloqueados").document(doc.getId())
                                                .delete()
                                                .addOnSuccessListener(unused -> {
                                                    Toast.makeText(this, "Data liberada!", Toast.LENGTH_SHORT).show();
                                                    carregarDiasBloqueados();
                                                }))
                                .setNegativeButton("Cancelar", null)
                                .show());

                        linha.addView(txtInfo);
                        linha.addView(btnRemover);
                        containerDiasBloqueados.addView(linha);
                    }
                });
    }
}