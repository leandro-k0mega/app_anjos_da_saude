package com.example.appanjosdasaude;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class AdicionarContato extends AppCompatActivity {

    private TextInputEditText edtNomeEmergencia;
    private TextInputEditText edtTelefoneEmergencia;
    private FirebaseUser user;
    private Button btnSalvar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_adicionar_contato);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        user = FirebaseAuth.getInstance().getCurrentUser();

        ImageButton btnVoltar = findViewById(R.id.btnVoltarEmergencia);
        edtNomeEmergencia = findViewById(R.id.edtNomeEmergencia);
        edtTelefoneEmergencia = findViewById(R.id.edtTelefoneEmergencia);
        btnSalvar = findViewById(R.id.btnSalvarEmergencia);
        Button btnPular = findViewById(R.id.btnPularEmergencia);

        btnSalvar.setOnClickListener(v -> salvarContatoEmergencia());
        btnPular.setOnClickListener(v -> irParaPerfil());

        btnVoltar.setOnClickListener(v -> finish());
    }

    private void salvarContatoEmergencia() {
        String nome = edtNomeEmergencia.getText() != null
                ? edtNomeEmergencia.getText().toString().trim() : "";
        String telefone = edtTelefoneEmergencia.getText() != null
                ? edtTelefoneEmergencia.getText().toString().trim() : "";

        if (nome.isEmpty() || telefone.isEmpty()) {
            Toast.makeText(this, "Preencha pelo menos o nome e o telefone do contato", Toast.LENGTH_SHORT).show();
            return;
        }

        if (user == null) {
            Toast.makeText(this, "Usuário não autenticado. Faça login novamente.", Toast.LENGTH_SHORT).show();
            return;
        }

        btnSalvar.setEnabled(false);

        Map<String, Object> contato = new HashMap<>();
        contato.put("contato_emergencia_nome", nome);
        contato.put("contato_emergencia_telefone", telefone);
        FirebaseFirestore.getInstance()
                .collection("usuarios")
                .document(user.getUid())
                .update(contato)
                .addOnSuccessListener(unused -> {
                    SharedPreferences prefs = getSharedPreferences("AnjosPrefs", MODE_PRIVATE);
                    prefs.edit()
                            .putString("nome_contato", nome)
                            .putString("telefone_contato", telefone)
                            .apply();

                    Toast.makeText(this, "Contato de emergência salvo!", Toast.LENGTH_SHORT).show();
                    irParaPerfil();
                })
                .addOnFailureListener(e -> {
                btnSalvar.setEnabled(true);
                Toast.makeText(this, "Erro ao salvar contato: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }

    private void irParaPerfil() {
        Intent intent = new Intent(AdicionarContato.this, Login.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        startActivity(intent);
        finish();
    }
}