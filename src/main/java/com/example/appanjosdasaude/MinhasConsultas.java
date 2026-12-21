package com.example.appanjosdasaude;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.card.MaterialCardView;

public class MinhasConsultas extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_minhas_consultas);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        ImageButton btnVoltar = findViewById(R.id.btnVoltarConsultas);
        Button btnCancelar = findViewById(R.id.btnCancelarConsulta);
        MaterialCardView cardConsulta = findViewById(R.id.cardConsulta);
        LinearLayout layoutSemConsultas = findViewById(R.id.layoutSemConsultas);

        btnVoltar.setOnClickListener(v -> finish());

        btnCancelar.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Cancelar consulta")
                    .setMessage("Tem certeza que deseja cancelar esta consulta?")
                    .setPositiveButton("Sim, cancelar", (dialog, which) -> {
                        cardConsulta.setVisibility(View.GONE);
                        layoutSemConsultas.setVisibility(View.VISIBLE);
                        Toast.makeText(this, "Consulta cancelada", Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton("Não", null)
                    .show();
        });
    }
}