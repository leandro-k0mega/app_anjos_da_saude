package com.example.appanjosdasaude;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class AdminHome extends AppCompatActivity {

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private TextView txtQtdConsultasHoje;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_admin_home);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        txtQtdConsultasHoje = findViewById(R.id.txtQtdConsultasHoje);
        Button btnAgenda = findViewById(R.id.btnAdminAgenda);
        Button btnBloquearDias = findViewById(R.id.btnAdminBloquearDias);
        Button btnMarcarRetorno = findViewById(R.id.btnAdminMarcarRetorno);
        Button btnEnviarAviso = findViewById(R.id.btnAdminEnviarAviso);
        Button btnSair = findViewById(R.id.btnSairAdmin);

        btnAgenda.setOnClickListener(v -> startActivity(new Intent(this, AdminAgenda.class)));
        btnBloquearDias.setOnClickListener(v -> startActivity(new Intent(this, AdminBloquearDias.class)));
        btnMarcarRetorno.setOnClickListener(v -> startActivity(new Intent(this, AdminMarcarRetorno.class)));
        btnEnviarAviso.setOnClickListener(v -> startActivity(new Intent(this, AdminEnviarAviso.class)));

        btnSair.setOnClickListener(v -> {
            mAuth.signOut();
            SharedPreferences prefs = getSharedPreferences("AnjosPrefs", MODE_PRIVATE);
            prefs.edit().clear().apply();

            Toast.makeText(this, "Sessão ADM encerrada.", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        carregarResumoHoje();
    }

    private void carregarResumoHoje() {
        SimpleDateFormat formato = new SimpleDateFormat("d 'de' MMMM 'de' yyyy", new Locale("pt", "BR"));
        String dataHoje = formato.format(new Date());

        db.collection("consultas")
                .whereEqualTo("data", dataHoje)
                .get()
                .addOnSuccessListener(query -> {
                    int ativas = 0;
                    for (DocumentSnapshot doc : query.getDocuments()) {
                        String status = doc.getString("status");
                        if (!"Cancelada".equals(status)) {
                            ativas++;
                        }
                    }
                    String texto = ativas == 1 ? "1 agendamento" : ativas + " agendamentos";
                    txtQtdConsultasHoje.setText(texto);
                })
                .addOnFailureListener(e -> txtQtdConsultasHoje.setText("Erro ao carregar"));
    }
}