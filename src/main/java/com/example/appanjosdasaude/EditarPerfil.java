package com.example.appanjosdasaude;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.InputType;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.EmailAuthProvider;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class EditarPerfil extends AppCompatActivity {

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private TextInputEditText edtsenha;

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

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        SharedPreferences prefs = getSharedPreferences("AnjosPrefs", MODE_PRIVATE);

        ImageButton btnVoltar = findViewById(R.id.btnVoltarEditarPerfil);
        Button btnSalvar = findViewById(R.id.btnSalvarPerfil);
        Button btnCancelar = findViewById(R.id.btnCancelarEdicao);

        TextInputEditText edtNome = findViewById(R.id.edtEditNome);
        TextInputEditText edtCPF = findViewById(R.id.edtEditCPF);
        TextInputEditText edtDataNasc = findViewById(R.id.edtEditDataNasc);
        TextInputEditText edtEmail = findViewById(R.id.edtEditEmail);
        TextInputEditText edtTelefone = findViewById(R.id.edtEditTelefone);
        edtsenha = findViewById(R.id.edtEditSenha);
        TextInputEditText edtcfr_senha = findViewById(R.id.edtEditConfirmarSenha);

        edtNome.setText(prefs.getString("nome_usuario", ""));
        edtCPF.setText(prefs.getString("cpf_usuario", ""));
        edtDataNasc.setText(prefs.getString("dt_nasc_usuario", ""));
        edtEmail.setText(prefs.getString("email_usuario", ""));
        edtTelefone.setText(prefs.getString("telefone_usuario", ""));

        FirebaseUser user = mAuth.getCurrentUser();
        if (user != null) {
            db.collection("usuarios").document(user.getUid()).get()
                    .addOnSuccessListener(doc -> {
                        if (doc.exists()) {
                            if (doc.getString("nome") != null)
                                edtNome.setText(doc.getString("nome"));
                            if (doc.getString("cpf") != null)
                                edtCPF.setText(doc.getString("cpf"));
                            if (doc.getString("dt_nasc") != null)
                                edtDataNasc.setText(doc.getString("dt_nasc"));
                            if (doc.getString("email") != null)
                                edtEmail.setText(doc.getString("email"));
                            if (doc.getString("telefone") != null)
                                edtTelefone.setText(doc.getString("telefone"));
                        }
                    });
        }

        btnVoltar.setOnClickListener(v -> finish());
        btnCancelar.setOnClickListener(v -> finish());

        btnSalvar.setOnClickListener(v -> {
            String nome = edtNome.getText() != null ? edtNome.getText().toString().trim() : "";
            String cpf = edtCPF.getText() != null ? edtCPF.getText().toString().trim() : "";
            String dtNasc = edtDataNasc.getText() != null ? edtDataNasc.getText().toString().trim() : "";
            String email = edtEmail.getText() != null ? edtEmail.getText().toString().trim() : "";
            String telefone = edtTelefone.getText() != null ? edtTelefone.getText().toString().trim() : "";
            String senha = edtsenha.getText() != null ? edtsenha.getText().toString().trim() : "";
            String confirmarSenha = edtcfr_senha.getText() != null ? edtcfr_senha.getText().toString().trim() : "";

            if (nome.isEmpty() || cpf.isEmpty() || dtNasc.isEmpty() || email.isEmpty() || telefone.isEmpty()) {
                Toast.makeText(this, "Preencha todos os campos", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!CPF.isCPFValido(cpf)) {
                edtCPF.setError("CPF inválido");
                edtCPF.requestFocus();
                return;
            }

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

            boolean querTrocarSenha = !senha.isEmpty() || !confirmarSenha.isEmpty();
            if (querTrocarSenha) {
                if (senha.length() < 6) {
                    edtsenha.setError("A senha deve ter pelo menos 6 caracteres");
                    edtsenha.requestFocus();
                    return;
                }
                if (!senha.matches(".*[A-Z].*")) {
                    edtsenha.setError("A senha deve conter pelo menos uma letra maiúscula");
                    edtsenha.requestFocus();
                    return;
                }
                if (!senha.matches(".*[a-z].*")) {
                    edtsenha.setError("A senha deve conter pelo menos uma letra minúscula");
                    edtsenha.requestFocus();
                    return;
                }
                if (!senha.matches(".*[^a-zA-Z0-9\\s].*")) {
                    edtsenha.setError("A senha deve conter pelo menos um caractere especial (ex: @, #, !, $)");
                    edtsenha.requestFocus();
                    return;
                }
                if (!senha.equals(confirmarSenha)) {
                    edtcfr_senha.setError("As senhas não coincidem");
                    edtcfr_senha.requestFocus();
                    return;
                }
            }

            if (user == null) {
                Toast.makeText(this, "Usuário não autenticado. Faça login novamente.", Toast.LENGTH_SHORT).show();
                return;
            }

            btnSalvar.setEnabled(false);

            String uidAtual = user.getUid();
            String cpfLimpo = cpf.replaceAll("[^0-9]", "");

            db.collection("usuarios")
                    .whereEqualTo("cpf", cpfLimpo)
                    .get()
                    .addOnSuccessListener(query -> {
                        boolean cpfEmOutraConta = false;
                        for (DocumentSnapshot doc : query.getDocuments()) {
                            if (!doc.getId().equals(uidAtual)) {
                                cpfEmOutraConta = true;
                                break;
                            }
                        }

                        if (cpfEmOutraConta) {
                            btnSalvar.setEnabled(true);
                            edtCPF.setError("Este CPF já está cadastrado em outra conta");
                            edtCPF.requestFocus();
                            return;
                        }

                        String emailAtual = user.getEmail() != null ? user.getEmail() : "";
                        boolean querTrocarEmail = !email.equals(emailAtual);

                        if (querTrocarEmail || querTrocarSenha) {
                            EditText inputSenhaAtual = new EditText(this);
                            inputSenhaAtual.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
                            inputSenhaAtual.setHint("Digite sua senha atual");

                            new AlertDialog.Builder(this)
                                    .setTitle("Confirmar alteração")
                                    .setMessage("Para alterar seu e-mail ou senha de login, confirme sua senha atual:")
                                    .setView(inputSenhaAtual)
                                    .setPositiveButton("Confirmar", (dialog, which) -> {
                                        String senhaAtual = inputSenhaAtual.getText().toString().trim();
                                        if (senhaAtual.isEmpty()) {
                                            Toast.makeText(this, "Senha atual obrigatória.", Toast.LENGTH_SHORT).show();
                                            btnSalvar.setEnabled(true);
                                            return;
                                        }

                                        AuthCredential credential = EmailAuthProvider.getCredential(emailAtual, senhaAtual);

                                        user.reauthenticate(credential)
                                                .addOnSuccessListener(unused -> {
                                                    if (querTrocarSenha) {
                                                        user.updatePassword(senha)
                                                                .addOnSuccessListener(ignored -> {
                                                                    if (querTrocarEmail) {
                                                                        enviarVerificacaoEmail(user, email, prefs, nome, cpfLimpo, dtNasc, telefone, btnSalvar);
                                                                    } else {
                                                                        Toast.makeText(this, "Senha atualizada com sucesso!", Toast.LENGTH_SHORT).show();
                                                                        salvarNoFirestore(user, prefs, nome, cpfLimpo, dtNasc, email, telefone, btnSalvar);
                                                                    }
                                                                })
                                                                .addOnFailureListener(e -> {
                                                                    btnSalvar.setEnabled(true);
                                                                    Toast.makeText(this, "Erro ao atualizar senha: " + e.getMessage(), Toast.LENGTH_LONG).show();
                                                                });
                                                    } else {
                                                        enviarVerificacaoEmail(user, email, prefs, nome, cpfLimpo, dtNasc, telefone, btnSalvar);
                                                    }
                                                })
                                                .addOnFailureListener(e -> {
                                                    btnSalvar.setEnabled(true);
                                                    Toast.makeText(this, "Senha atual incorreta.", Toast.LENGTH_SHORT).show();
                                                });
                                    })
                                    .setNegativeButton("Cancelar", (dialog, which) -> btnSalvar.setEnabled(true))
                                    .show();
                        } else {
                            salvarNoFirestore(user, prefs, nome, cpfLimpo, dtNasc, email, telefone, btnSalvar);
                        }
                    })
                    .addOnFailureListener(e -> {
                        btnSalvar.setEnabled(true);
                        Toast.makeText(this, "Erro ao verificar CPF: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
        });
    }

    private void enviarVerificacaoEmail(FirebaseUser user, String novoEmail, SharedPreferences prefs,
                                        String nome, String cpf, String dtNasc, String telefone, Button btnSalvar) {
        user.verifyBeforeUpdateEmail(novoEmail)
                .addOnSuccessListener(ignored -> {
                    Toast.makeText(this,
                            "Enviamos um link de confirmação para " + novoEmail + ". Confirme para atualizar seu login!",
                            Toast.LENGTH_LONG).show();
                    salvarNoFirestore(user, prefs, nome, cpf, dtNasc, novoEmail, telefone, btnSalvar);
                })
                .addOnFailureListener(e -> {
                    btnSalvar.setEnabled(true);
                    Toast.makeText(this, "Erro ao atualizar e-mail: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }

    private void salvarNoFirestore(FirebaseUser user, SharedPreferences prefs,
                                   String nome, String cpf, String dtNasc,
                                   String email, String telefone, Button btnSalvar) {
        Map<String, Object> atualizacoes = new HashMap<>();
        atualizacoes.put("nome", nome);
        atualizacoes.put("cpf", cpf);
        atualizacoes.put("dt_nasc", dtNasc);
        atualizacoes.put("email", email);
        atualizacoes.put("telefone", telefone);

        db.collection("usuarios").document(user.getUid())
                .update(atualizacoes)
                .addOnSuccessListener(unused -> {
                    prefs.edit()
                            .putString("nome_usuario", nome)
                            .putString("cpf_usuario", cpf)
                            .putString("dt_nasc_usuario", dtNasc)
                            .putString("email_usuario", email)
                            .putString("telefone_usuario", telefone)
                            .apply();

                    Toast.makeText(this, "Dados atualizados com sucesso!", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    btnSalvar.setEnabled(true);
                    Toast.makeText(this, "Erro ao atualizar dados: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }
}