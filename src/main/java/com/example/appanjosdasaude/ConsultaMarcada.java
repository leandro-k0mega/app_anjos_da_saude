package com.example.appanjosdasaude;

import android.annotation.SuppressLint;
import android.content.Intent;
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

public class ConsultaMarcada extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_consulta_marcada);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        ImageButton btnVoltar = findViewById(R.id.btnVoltar);
        TextView txtDataSelecionada = findViewById(R.id.textView2);
        Button btnCancelar = findViewById(R.id.btnCancelar);
        Button btnConfirmar = findViewById(R.id.btnConfirmar);

        btnVoltar.setOnClickListener(v -> finish());

        String dataRecebida = getIntent().getStringExtra("DATA_SELECIONADA");
        if (dataRecebida != null && !dataRecebida.isEmpty()) {
            txtDataSelecionada.setText(dataRecebida);
        }

        btnCancelar.setOnClickListener(v -> {
            Toast.makeText(this, "Consulta cancelada!", Toast.LENGTH_SHORT).show();
        });

        btnConfirmar.setOnClickListener(v -> {
            Toast.makeText(this, "Presença confirmada!", Toast.LENGTH_SHORT).show();
        });
    }
}