package com.example.appanjosdasaude;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import android.content.Intent;
import android.content.SharedPreferences;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

public class Login extends AppCompatActivity {

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_login);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        ImageButton btnVoltar = findViewById(R.id.btnVoltarLogin);
        TextInputEditText edtEmail = findViewById(R.id.edtEmail);
        TextInputEditText edtSenha = findViewById(R.id.edtSenha);
        TextView txtEsqueciSenha = findViewById(R.id.txtEsqueciSenha);
        Button btnEntrar = findViewById(R.id.btnEntrar);
        Button btnCadastrar = findViewById(R.id.btnCadastrar);

        btnVoltar.setOnClickListener(v -> finish());

        txtEsqueciSenha.setOnClickListener(v -> {
            EditText inputEmail = new EditText(this);
            inputEmail.setHint("Digite seu e-mail cadastrado");
            inputEmail.setInputType(android.text.InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);

            String emailDigitado = edtEmail.getText() != null ? edtEmail.getText().toString().trim() : "";
            if (!emailDigitado.isEmpty()) {
                inputEmail.setText(emailDigitado);
            }

            new androidx.appcompat.app.AlertDialog.Builder(this)
                    .setTitle("Recuperar senha")
                    .setMessage("Informe seu e-mail para receber o link de redefinição de senha:")
                    .setView(inputEmail)
                    .setPositiveButton("Enviar", (dialog, which) -> {
                        String emailRecuperacao = inputEmail.getText().toString().trim();

                        if (emailRecuperacao.isEmpty()) {
                            Toast.makeText(this, "Digite um e-mail válido.", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        mAuth.sendPasswordResetEmail(emailRecuperacao)
                                .addOnSuccessListener(unused ->
                                        Toast.makeText(this,
                                                "Enviamos um link de redefinição para " + emailRecuperacao + ". Verifique sua caixa de entrada e o spam!",
                                                Toast.LENGTH_LONG).show()
                                )
                                .addOnFailureListener(e ->
                                        Toast.makeText(this,
                                                "Erro ao enviar e-mail: " + e.getMessage(),
                                                Toast.LENGTH_LONG).show()
                                );
                    })
                    .setNegativeButton("Cancelar", null)
                    .show();
        });

        btnEntrar.setOnClickListener(v -> {
            String email = edtEmail.getText() != null ? edtEmail.getText().toString().trim() : "";
            String senha = edtSenha.getText() != null ? edtSenha.getText().toString().trim() : "";

            if (email.isEmpty() || senha.isEmpty()) {
                Toast.makeText(this, "Preencha e-mail e senha", Toast.LENGTH_SHORT).show();
                return;
            }

            btnEntrar.setEnabled(false);

            mAuth.signInWithEmailAndPassword(email, senha)
                    .addOnSuccessListener(authResult -> {
                        FirebaseUser user = authResult.getUser();
                        if (user == null) {
                            btnEntrar.setEnabled(true);
                            Toast.makeText(this, "Erro ao obter dados da conta.", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        String uid = user.getUid();
                        String emailReal = user.getEmail() != null ? user.getEmail() : email;

                        db.collection("usuarios").document(uid).get()
                                .addOnSuccessListener(doc -> {
                                    SharedPreferences prefs = getSharedPreferences("AnjosPrefs", MODE_PRIVATE);
                                    SharedPreferences.Editor editor = prefs.edit()
                                            .putBoolean("logado", true)
                                            .putString("uid_usuario", uid)
                                            .putString("email_usuario", emailReal);

                                    if (doc.exists()) {
                                        if (doc.getString("nome") != null)
                                            editor.putString("nome_usuario", doc.getString("nome"));
                                        if (doc.getString("cpf") != null)
                                            editor.putString("cpf_usuario", doc.getString("cpf"));
                                        if (doc.getString("dt_nasc") != null)
                                            editor.putString("dt_nasc_usuario", doc.getString("dt_nasc"));
                                        if (doc.getString("telefone") != null)
                                            editor.putString("telefone_usuario", doc.getString("telefone"));
                                        if (doc.getString("role") != null)
                                            editor.putString("role_usuario", doc.getString("role"));
                                        if (doc.getString("contato_emergencia_nome") != null)
                                            editor.putString("nome_contato", doc.getString("contato_emergencia_nome"));
                                        if (doc.getString("contato_emergencia_telefone") != null)
                                            editor.putString("telefone_contato", doc.getString("contato_emergencia_telefone"));
                                    }

                                    String role = (doc.exists() && doc.getString("role") != null)
                                            ? doc.getString("role")
                                            : "paciente";

                                    editor.putString("role_usuario", role);
                                    editor.apply();

                                    if ("admin".equals(role)) {
                                        Toast.makeText(this, "Bem-vindo(a), Administrador!", Toast.LENGTH_SHORT).show();
                                        startActivity(new Intent(Login.this, AdminHome.class));
                                    } else {
                                        Toast.makeText(this, "Bem-vindo(a)!", Toast.LENGTH_SHORT).show();
                                        startActivity(new Intent(Login.this, MeuPerfil.class));
                                    }
                                    finish();
                                })
                                .addOnFailureListener(e -> {
                                    SharedPreferences prefs = getSharedPreferences("AnjosPrefs", MODE_PRIVATE);
                                    prefs.edit()
                                            .putBoolean("logado", true)
                                            .putString("uid_usuario", uid)
                                            .putString("email_usuario", emailReal)
                                            .apply();

                                    startActivity(new Intent(Login.this, MeuPerfil.class));
                                    finish();
                                });
                    })
                    .addOnFailureListener(e -> {
                        btnEntrar.setEnabled(true);
                        Toast.makeText(this, "E-mail ou senha inválidos.", Toast.LENGTH_SHORT).show();
                    });
        });

        btnCadastrar.setOnClickListener(v -> {
            Intent intent = new Intent(Login.this, Cadastro.class);
            startActivity(intent);
        });
    }
}