package com.example.appanjosdasaude;

import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class AdminEnviarAviso extends AppCompatActivity {

    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_admin_enviar_aviso);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        db = FirebaseFirestore.getInstance();

        ImageButton btnVoltar = findViewById(R.id.btnVoltarEnviarAviso);
        TextInputEditText edtTitulo = findViewById(R.id.edtTituloAviso);
        TextInputEditText edtMensagem = findViewById(R.id.edtMensagemAviso);
        Button btnPublicar = findViewById(R.id.btnPublicarAviso);

        btnVoltar.setOnClickListener(v -> finish());

        btnPublicar.setOnClickListener(v -> {
            String titulo = edtTitulo.getText() != null ? edtTitulo.getText().toString().trim() : "";
            String mensagem = edtMensagem.getText() != null ? edtMensagem.getText().toString().trim() : "";

            if (titulo.isEmpty() || mensagem.isEmpty()) {
                Toast.makeText(this, "Preencha título e mensagem.", Toast.LENGTH_SHORT).show();
                return;
            }

            btnPublicar.setEnabled(false);

            Map<String, Object> aviso = new HashMap<>();
            aviso.put("titulo", titulo);
            aviso.put("mensagem", mensagem);
            aviso.put("criadoEm", FieldValue.serverTimestamp());

            db.collection("avisos")
                    .add(aviso)
                    .addOnSuccessListener(ref -> {
                        Toast.makeText(this, "Aviso publicado com sucesso!", Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .addOnFailureListener(e -> {
                        btnPublicar.setEnabled(true);
                        Toast.makeText(this, "Erro ao publicar aviso: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
        });
    }
}