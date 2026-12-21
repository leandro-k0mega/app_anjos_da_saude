package com.example.appanjosdasaude;

import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

public class DocumentoLegal extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_documento_legal);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        ImageButton btnVoltar = findViewById(R.id.btnVoltarDoc);
        TextView txtTitulo = findViewById(R.id.txtTituloDoc);
        TextView txtConteudo = findViewById(R.id.txtConteudoDoc);

        btnVoltar.setOnClickListener(v -> finish());

        String titulo = getIntent().getStringExtra("TITULO");
        String conteudo = getIntent().getStringExtra("CONTEUDO");

        if (titulo != null) txtTitulo.setText(titulo);
        if (conteudo != null) txtConteudo.setText(conteudo);
    }
}