package com.example.appanjosdasaude;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import org.w3c.dom.Text;

public class MeuPerfil extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_meu_perfil);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        ImageButton btnVoltar = findViewById(R.id.btnVoltar2);
        Button btnLogout = findViewById(R.id.btnSair);
        Button btnEditar = findViewById(R.id.btnEditar);

        btnVoltar.setOnClickListener(v -> finish());

        SharedPreferences prefs = getSharedPreferences("AnjosPrefs", MODE_PRIVATE);
        String nome = prefs.getString("nome_usuario", "");
        String email = prefs.getString("email_usuario", "");
        String cpf = prefs.getString("cpf_usuario", "");
        String dt_nasc = prefs.getString("dt_nasc_usuario", "");
        String telefone = prefs.getString("telefone_usuario", "");
        String nome_contato = prefs.getString("nome_contato", "");
        String telefone_contato = prefs.getString("telefone_contato", "");

        TextView txtNomePerfil = findViewById(R.id.textNomeUsuario);
        TextView txtEmailPerfil = findViewById(R.id.textEmailUsuario);
        TextView txtCPFperfil = findViewById(R.id.textCPFUsuario);
        TextView txtDataNasc = findViewById(R.id.textDnUsuario);
        TextView txtTelefone = findViewById(R.id.textTelefoneUsuario);
        TextView txtNomeContato = findViewById(R.id.textNome);
        TextView txtTelefoneContato = findViewById(R.id.textTelefone);

        txtNomePerfil.setText(nome);
        txtEmailPerfil.setText(email);
        txtCPFperfil.setText(cpf);
        txtDataNasc.setText(dt_nasc);
        txtTelefone.setText(telefone);
        txtNomeContato.setText(nome_contato);
        txtTelefoneContato.setText(telefone_contato);

        btnLogout.setOnClickListener(v -> {
            new androidx.appcompat.app.AlertDialog.Builder(this)
                    .setTitle("Sair da conta")
                    .setMessage("Tem certeza que deseja sair?")
                    .setPositiveButton("Sair", (dialog, which) -> {
                        prefs.edit().clear().apply();

                        Intent intent = new Intent(MeuPerfil.this, MainActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                        finish();
                    })
                    .setNegativeButton("Cancelar", null)
                    .show();
        });

        btnEditar.setOnClickListener(v -> startActivity(new Intent(MeuPerfil.this, EditarPerfil.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        SharedPreferences prefs = getSharedPreferences("AnjosPrefs", MODE_PRIVATE);
        ((TextView) findViewById(R.id.textNomeUsuario)).setText(prefs.getString("nome_usuario", ""));
        ((TextView) findViewById(R.id.textEmailUsuario)).setText(prefs.getString("email_usuario", ""));
        ((TextView) findViewById(R.id.textCPFUsuario)).setText(prefs.getString("cpf_usuario", ""));
        ((TextView) findViewById(R.id.textDnUsuario)).setText(prefs.getString("dt_nasc_usuario", ""));
        ((TextView) findViewById(R.id.textTelefoneUsuario)).setText(prefs.getString("telefone_usuario", ""));
        ((TextView) findViewById(R.id.textNome)).setText(prefs.getString("nome_contato", ""));
        ((TextView) findViewById(R.id.textTelefone)).setText(prefs.getString("telefone_contato", ""));
    }
}