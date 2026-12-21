package com.example.appanjosdasaude;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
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

public class Configuracoes extends AppCompatActivity {

    private static final String PREFS_NAME = "AnjosPrefs";
    private static final String KEY_LEMBRETES = "config_lembretes";
    private static final String KEY_AVISOS = "config_avisos";
    private static final String KEY_MODO_ESCURO = "config_modo_escuro";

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

        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        ImageButton btnVoltar = findViewById(R.id.btnVoltarConfig);
        btnVoltar.setOnClickListener(v -> finish());
        SwitchMaterial switchLembretes = findViewById(R.id.switchLembretes);
        SwitchMaterial switchAvisos = findViewById(R.id.switchAvisos);
        SwitchMaterial switchModoEscuro = findViewById(R.id.switchModoEscuro);
        
        switchLembretes.setChecked(prefs.getBoolean(KEY_LEMBRETES, true));
        switchAvisos.setChecked(prefs.getBoolean(KEY_AVISOS, true));
        switchModoEscuro.setChecked(prefs.getBoolean(KEY_MODO_ESCURO, false));

        // Salva as alterações nos switches
        switchLembretes.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefs.edit().putBoolean(KEY_LEMBRETES, isChecked).apply();
            String msg = isChecked ? "Lembretes ativados" : "Lembretes desativados";
            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
        });

        switchAvisos.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefs.edit().putBoolean(KEY_AVISOS, isChecked).apply();
            String msg = isChecked ? "Avisos ativados" : "Avisos desativados";
            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
        });

        switchModoEscuro.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefs.edit().putBoolean(KEY_MODO_ESCURO, isChecked).apply();
            if (isChecked) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
            }
        });

        Button btnEditarContato = findViewById(R.id.btnEditarContatoEmergencia);
        Button btnPolitica = findViewById(R.id.btnPoliticaPrivacidade);
        Button btnTermos = findViewById(R.id.btnTermosUso);
        Button btnLimparDados = findViewById(R.id.btnLimparDados);

        btnEditarContato.setOnClickListener(v -> {
            Intent intent = new Intent(Configuracoes.this, AdicionarContato.class);
            startActivity(intent);
        });

        btnVoltar.setOnClickListener(v -> finish());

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
            new AlertDialog.Builder(this)
                    .setTitle("Limpar dados locais")
                    .setMessage("Isso apagará seu cadastro, contato de emergência e preferências salvas neste aparelho. Deseja continuar?")
                    .setPositiveButton("Apagar", (dialog, which) -> {
                        prefs.edit().clear().apply();
                        Toast.makeText(this, "Dados locais apagados", Toast.LENGTH_SHORT).show();

                        Intent intent = new Intent(Configuracoes.this, MainActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                        finish();
                    })
                    .setNegativeButton("Cancelar", null)
                    .show();
        });
    }
}