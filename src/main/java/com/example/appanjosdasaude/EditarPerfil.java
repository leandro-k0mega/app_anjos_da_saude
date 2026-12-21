package com.example.appanjosdasaude;

import android.content.SharedPreferences;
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

public class EditarPerfil extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_editar_perfil);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        SharedPreferences prefs = getSharedPreferences("AnjosPrefs", MODE_PRIVATE);

        ImageButton btnVoltar = findViewById(R.id.btnVoltarEditarPerfil);
        Button btnSalvar = findViewById(R.id.btnSalvarPerfil);
        Button btnCancelar = findViewById(R.id.btnCancelarEdicao);

        TextInputEditText edtNome = findViewById(R.id.edtEditNome);
        TextInputEditText edtCPF = findViewById(R.id.edtEditCPF);
        TextInputEditText edtDataNasc = findViewById(R.id.edtEditDataNasc);
        TextInputEditText edtEmail = findViewById(R.id.edtEditEmail);
        TextInputEditText edtTelefone = findViewById(R.id.edtEditTelefone);

        edtNome.setText(prefs.getString("nome_usuario", ""));
        edtCPF.setText(prefs.getString("cpf_usuario", ""));
        edtDataNasc.setText(prefs.getString("dt_nasc_usuario", ""));
        edtEmail.setText(prefs.getString("email_usuario", ""));
        edtTelefone.setText(prefs.getString("telefone_usuario", ""));

        btnVoltar.setOnClickListener(v -> finish());
        btnCancelar.setOnClickListener(v -> finish());

        btnSalvar.setOnClickListener(v -> {
            String nome = edtNome.getText() != null ? edtNome.getText().toString().trim() : "";
            String cpf = edtCPF.getText() != null ? edtCPF.getText().toString().trim() : "";
            String dtNasc = edtDataNasc.getText() != null ? edtDataNasc.getText().toString().trim() : "";
            String email = edtEmail.getText() != null ? edtEmail.getText().toString().trim() : "";
            String telefone = edtTelefone.getText() != null ? edtTelefone.getText().toString().trim() : "";

            if (nome.isEmpty() || cpf.isEmpty() || dtNasc.isEmpty() || email.isEmpty() || telefone.isEmpty()) {
                Toast.makeText(this, "Preencha todos os campos", Toast.LENGTH_SHORT).show();
                return;
            }

            prefs.edit()
                    .putString("nome_usuario", nome)
                    .putString("cpf_usuario", cpf)
                    .putString("dt_nasc_usuario", dtNasc)
                    .putString("email_usuario", email)
                    .putString("telefone_usuario", telefone)
                    .apply();

            Toast.makeText(this, "Dados atualizados com sucesso!", Toast.LENGTH_SHORT).show();
            finish();
        });
    }
}