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
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class Cadastro extends AppCompatActivity {

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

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

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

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

            if (senha.length() < 6 || !senha.matches(".*[A-Z].*") || !senha.matches(".*[a-z].*") || !senha.matches(".*[^a-zA-Z0-9\\s].*")) {
                edtSenha.setError("A senha deve ter pelo menos 6 caracteres, uma letra maiúscula, uma letra minúscula e um caractere especial (ex: @, #, !, $)");
                edtSenha.requestFocus();
                return;
            }

            if (!CPF.isCPFValido(cpf)) {
                edtCPF.setError("CPF inválido");
                edtCPF.requestFocus();
                return;
            }

            // Validação da data de nascimento (não pode ser futura nem inválida)
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", new Locale("pt", "BR"));
            sdf.setLenient(false);
            try {
                Date dataNasc = sdf.parse(dtNasc);
                Calendar hoje = Calendar.getInstance();
                hoje.set(Calendar.HOUR_OF_DAY, 23);
                hoje.set(Calendar.MINUTE, 59);
                hoje.set(Calendar.SECOND, 59);
                hoje.set(Calendar.MILLISECOND, 999);

                if (dataNasc == null || dataNasc.after(hoje.getTime())) {
                    edtDataNasc.setError("A data de nascimento não pode ser futura");
                    edtDataNasc.requestFocus();
                    return;
                }
            } catch (ParseException e) {
                edtDataNasc.setError("Use o formato dd/MM/yyyy");
                edtDataNasc.requestFocus();
                return;
            }

            String cpfLimpo = cpf.replaceAll("[^0-9]", "");

            btnFinalizar.setEnabled(false);

            db.collection("usuarios")
                    .whereEqualTo("cpf", cpfLimpo)
                    .get()
                    .addOnSuccessListener(query -> {
                        if (!query.isEmpty()) {
                            btnFinalizar.setEnabled(true);
                            Toast.makeText(this, "Este CPF já está cadastrado em outra conta.", Toast.LENGTH_LONG).show();
                            return;
                        }

                        mAuth.createUserWithEmailAndPassword(email, senha)
                                .addOnSuccessListener(authResult -> {
                                    FirebaseUser user = authResult.getUser();
                                    if (user == null) {
                                        btnFinalizar.setEnabled(true);
                                        Toast.makeText(this, "Erro ao obter usuário criado.", Toast.LENGTH_SHORT).show();
                                        return;
                                    }

                                    String uid = user.getUid();

                                    Map<String, Object> dadosUsuario = new HashMap<>();
                                    dadosUsuario.put("uid", uid);
                                    dadosUsuario.put("nome", nome);
                                    dadosUsuario.put("cpf", cpfLimpo);
                                    dadosUsuario.put("dt_nasc", dtNasc);
                                    dadosUsuario.put("email", email);
                                    dadosUsuario.put("telefone", telefone);
                                    dadosUsuario.put("role", "paciente");
                                    dadosUsuario.put("criadoEm", FieldValue.serverTimestamp());

                                    db.collection("usuarios").document(uid)
                                            .set(dadosUsuario)
                                            .addOnSuccessListener(unused -> {
                                                SharedPreferences prefs = getSharedPreferences("AnjosPrefs", MODE_PRIVATE);
                                                prefs.edit()
                                                        .putBoolean("logado", true)
                                                        .putString("uid_usuario", uid)
                                                        .putString("nome_usuario", nome)
                                                        .putString("email_usuario", email)
                                                        .putString("cpf_usuario", cpfLimpo)
                                                        .putString("dt_nasc_usuario", dtNasc)
                                                        .putString("telefone_usuario", telefone)
                                                        .putString("role_usuario", "paciente")
                                                        .apply();

                                                Toast.makeText(this, "Cadastro realizado com sucesso!", Toast.LENGTH_SHORT).show();

                                                Intent intent = new Intent(Cadastro.this, AdicionarContato.class);
                                                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
                                                startActivity(intent);
                                                finish();
                                            })
                                            .addOnFailureListener(e -> {
                                                btnFinalizar.setEnabled(true);
                                                Toast.makeText(this, "Erro ao salvar dados: " + e.getMessage(), Toast.LENGTH_LONG).show();
                                            });
                                })
                                .addOnFailureListener(e -> {
                                    btnFinalizar.setEnabled(true);
                                    Toast.makeText(this, "Erro no cadastro: " + e.getMessage(), Toast.LENGTH_LONG).show();
                                });
                    })
                    .addOnFailureListener(e -> {
                        btnFinalizar.setEnabled(true);
                        Toast.makeText(this, "Erro ao verificar CPF: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });

        });
    }
}
