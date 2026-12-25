package com.example.appanjosdasaude;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.InputType;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.EmailAuthProvider;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;
import com.google.firebase.firestore.WriteBatch;

import java.util.HashMap;
import java.util.Map;

public class Configuracoes extends AppCompatActivity {

    private static final String PREFS_NAME = "AnjosPrefs";
    private static final String KEY_LEMBRETES = "config_lembretes";
    private static final String KEY_AVISOS = "config_avisos";
    private static final String KEY_MODO_ESCURO = "config_modo_escuro";

    private FirebaseFirestore db;
    private boolean carregandoPreferencias = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_configuracoes);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        db = FirebaseFirestore.getInstance();
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        ImageButton btnVoltar = findViewById(R.id.btnVoltarConfig);
        btnVoltar.setOnClickListener(v -> finish());

        SwitchMaterial switchLembretes = findViewById(R.id.switchLembretes);
        SwitchMaterial switchAvisos = findViewById(R.id.switchAvisos);
        SwitchMaterial switchModoEscuro = findViewById(R.id.switchModoEscuro);

        switchLembretes.setChecked(prefs.getBoolean(KEY_LEMBRETES, true));
        switchAvisos.setChecked(prefs.getBoolean(KEY_AVISOS, true));
        switchModoEscuro.setChecked(prefs.getBoolean(KEY_MODO_ESCURO, false));

        // Busca preferências salvas no Firestore para o usuário logado
        carregarPreferenciasDoFirebase(prefs, switchLembretes, switchAvisos, switchModoEscuro);

        switchLembretes.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (carregandoPreferencias) return;

            salvarPreferencia(prefs, KEY_LEMBRETES, isChecked);

            if (isChecked && android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                if (checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)
                        != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                    requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS}, 101);
                }
            }
            String msg = isChecked ? "Lembretes ativados" : "Lembretes desativados";
            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
        });

        switchAvisos.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (carregandoPreferencias) return;

            salvarPreferencia(prefs, KEY_AVISOS, isChecked);
            String msg = isChecked ? "Avisos ativados" : "Avisos desativados";
            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
        });

        switchModoEscuro.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (carregandoPreferencias) return;

            salvarPreferencia(prefs, KEY_MODO_ESCURO, isChecked);
            AppCompatDelegate.setDefaultNightMode(
                    isChecked ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO
            );
        });

        Button btnEditarContato = findViewById(R.id.btnEditarContatoEmergencia);
        Button btnPolitica = findViewById(R.id.btnPoliticaPrivacidade);
        Button btnTermos = findViewById(R.id.btnTermosUso);
        Button btnLimparDados = findViewById(R.id.btnLimparDados);

        btnEditarContato.setOnClickListener(v -> {
            Intent intent = new Intent(Configuracoes.this, AdicionarContato.class);
            startActivity(intent);
        });

        btnPolitica.setOnClickListener(v -> {
            Intent intent = new Intent(Configuracoes.this, DocumentoLegal.class);
            intent.putExtra("TITULO", "Política de Privacidade");
            intent.putExtra("CONTEUDO", getString(R.string.texto_privacidade));
            startActivity(intent);
        });

        btnTermos.setOnClickListener(v -> {
            Intent intent = new Intent(Configuracoes.this, DocumentoLegal.class);
            intent.putExtra("TITULO", "Termos de Uso");
            intent.putExtra("CONTEUDO", getString(R.string.texto_termos));
            startActivity(intent);
        });

        btnLimparDados.setOnClickListener(v -> {
            FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
            if (user == null) {
                Toast.makeText(this, "Nenhum usuário logado.", Toast.LENGTH_SHORT).show();
                return;
            }

            EditText inputSenha = new EditText(this);
            inputSenha.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
            inputSenha.setHint("Digite sua senha atual");

            new AlertDialog.Builder(this)
                    .setTitle("Apagar conta")
                    .setMessage("Isso apagará permanentemente sua conta, seus dados e suas consultas. Para confirmar, digite sua senha atual:")
                    .setView(inputSenha)
                    .setPositiveButton("Apagar conta", (dialog, which) -> {
                        String senhaAtual = inputSenha.getText().toString().trim();
                        if (senhaAtual.isEmpty()) {
                            Toast.makeText(this, "Senha obrigatória para apagar a conta.", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        String emailAtual = user.getEmail();
                        if (emailAtual == null || emailAtual.isEmpty()) {
                            Toast.makeText(this, "Não foi possível obter o e-mail da conta.", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        btnLimparDados.setEnabled(false);

                        AuthCredential credential = EmailAuthProvider.getCredential(emailAtual, senhaAtual);
                        user.reauthenticate(credential)
                                .addOnSuccessListener(unused -> apagarDadosEConta(user, prefs, btnLimparDados))
                                .addOnFailureListener(e -> {
                                    btnLimparDados.setEnabled(true);
                                    Toast.makeText(this, "Senha incorreta.", Toast.LENGTH_SHORT).show();
                                });
                    })
                    .setNegativeButton("Cancelar", null)
                    .show();
        });
    }

    private void carregarPreferenciasDoFirebase(SharedPreferences prefs,
                                                SwitchMaterial switchLembretes,
                                                SwitchMaterial switchAvisos,
                                                SwitchMaterial switchModoEscuro) {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) return;

        db.collection("usuarios").document(user.getUid())
                .get()
                .addOnSuccessListener(doc -> {
                    if (!doc.exists()) return;

                    Object prefObj = doc.get("preferencias");
                    if (!(prefObj instanceof Map)) return;

                    Map<?, ?> prefMap = (Map<?, ?>) prefObj;
                    carregandoPreferencias = true;

                    SharedPreferences.Editor editor = prefs.edit();

                    if (prefMap.get(KEY_LEMBRETES) instanceof Boolean) {
                        boolean val = (Boolean) prefMap.get(KEY_LEMBRETES);
                        switchLembretes.setChecked(val);
                        editor.putBoolean(KEY_LEMBRETES, val);
                    }
                    if (prefMap.get(KEY_AVISOS) instanceof Boolean) {
                        boolean val = (Boolean) prefMap.get(KEY_AVISOS);
                        switchAvisos.setChecked(val);
                        editor.putBoolean(KEY_AVISOS, val);
                    }
                    if (prefMap.get(KEY_MODO_ESCURO) instanceof Boolean) {
                        boolean val = (Boolean) prefMap.get(KEY_MODO_ESCURO);
                        switchModoEscuro.setChecked(val);
                        editor.putBoolean(KEY_MODO_ESCURO, val);
                    }

                    editor.apply();
                    carregandoPreferencias = false;
                });
    }

    private void salvarPreferencia(SharedPreferences prefs, String chave, boolean valor) {
        prefs.edit().putBoolean(chave, valor).apply();

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) return;

        Map<String, Object> prefData = new HashMap<>();
        prefData.put(chave, valor);

        Map<String, Object> root = new HashMap<>();
        root.put("preferencias", prefData);

        db.collection("usuarios").document(user.getUid())
                .set(root, SetOptions.merge());
    }

    private void apagarDadosEConta(FirebaseUser user, SharedPreferences prefs, Button btnLimparDados) {
        String uid = user.getUid();

        db.collection("consultas")
                .whereEqualTo("pacienteId", uid)
                .get()
                .addOnSuccessListener(query -> {
                    WriteBatch batch = db.batch();
                    for (DocumentSnapshot doc : query.getDocuments()) {
                        batch.delete(doc.getReference());
                    }

                    batch.delete(db.collection("usuarios").document(uid));

                    batch.commit()
                            .addOnSuccessListener(unused -> {
                                user.delete()
                                        .addOnSuccessListener(deleted -> {
                                            prefs.edit().clear().apply();
                                            Toast.makeText(this, "Conta apagada com sucesso.", Toast.LENGTH_SHORT).show();

                                            Intent intent = new Intent(Configuracoes.this, MainActivity.class);
                                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                                            startActivity(intent);
                                            finish();
                                        })
                                        .addOnFailureListener(e -> {
                                            btnLimparDados.setEnabled(true);
                                            Toast.makeText(this, "Erro ao excluir conta do login: " + e.getMessage(), Toast.LENGTH_LONG).show();
                                        });
                            })
                            .addOnFailureListener(e -> {
                                btnLimparDados.setEnabled(true);
                                Toast.makeText(this, "Erro ao apagar dados do banco: " + e.getMessage(), Toast.LENGTH_LONG).show();
                            });
                })
                .addOnFailureListener(e -> {
                    btnLimparDados.setEnabled(true);
                    Toast.makeText(this, "Erro ao buscar consultas: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }
}