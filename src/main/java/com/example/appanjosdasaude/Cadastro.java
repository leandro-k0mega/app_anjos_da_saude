package com.example.appanjosdasaude;

import android.content.Intent;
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

public class Cadastro extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_cadastro);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        ImageButton btnVoltar = findViewById(R.id.btnVoltarCadastro);
        TextInputEditText edtNome = findViewById(R.id.edtNomeCadastro);
        TextInputEditText edtCPF = findViewById(R.id.edtCPF);
        TextInputEditText edtDataNasc = findViewById(R.id.edtDataNasc);
        TextInputEditText edtEmail = findViewById(R.id.edtEmailCadastro);
        TextInputEditText edtTelefone = findViewById(R.id.edtTelefoneUsuario);
        TextInputEditText edtSenha = findViewById(R.id.edtSenhaCadastro);
        TextInputEditText edtConfirmarSenha = findViewById(R.id.edtConfirmarSenha);
        Button btnFinalizar = findViewById(R.id.btnFinalizarCadastro);

        btnVoltar.setOnClickListener(v -> finish());

        btnFinalizar.setOnClickListener(v -> {
            String nome = edtNome.getText() != null ? edtNome.getText().toString().trim() : "";
            String cpf = edtCPF.getText() != null ? edtCPF.getText().toString().trim() : "";
            String dtNasc = edtDataNasc.getText() != null ? edtDataNasc.getText().toString().trim() : "";
            String email = edtEmail.getText() != null ? edtEmail.getText().toString().trim() : "";
            String telefone = edtTelefone.getText() != null ? edtTelefone.getText().toString().trim() : "";
            String senha = edtSenha.getText() != null ? edtSenha.getText().toString().trim() : "";
            String confirmarSenha = edtConfirmarSenha.getText() != null ? edtConfirmarSenha.getText().toString().trim() : "";

            if (nome.isEmpty() || cpf.isEmpty() || dtNasc.isEmpty() || email.isEmpty() || telefone.isEmpty() || senha.isEmpty() || confirmarSenha.isEmpty()) {
                Toast.makeText(this, "Preencha todos os campos", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!senha.equals(confirmarSenha)) {
                Toast.makeText(this, "As senhas não coincidem", Toast.LENGTH_SHORT).show();
                return;
            }

            SharedPreferences prefs = getSharedPreferences("AnjosPrefs", MODE_PRIVATE);
            prefs.edit()
                    .putBoolean("logado", true)
                    .putString("nome_usuario", nome)
                    .putString("email_usuario", email)
                    .putString("cpf_usuario", cpf)
                    .putString("dt_nasc_usuario", dtNasc)
                    .putString("telefone_usuario", telefone)
                    .apply();

            Toast.makeText(this, "Cadastro realizado com sucesso!", Toast.LENGTH_SHORT).show();

            Intent intent = new Intent(Cadastro.this, AdicionarContato.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
            finish();
        });
    }
}