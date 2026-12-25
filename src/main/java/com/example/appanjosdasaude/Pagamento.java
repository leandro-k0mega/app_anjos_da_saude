package com.example.appanjosdasaude;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.journeyapps.barcodescanner.BarcodeEncoder;

import org.json.JSONObject;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class Pagamento extends AppCompatActivity {

    private static final String BACKEND_URL = "http://10.0.2.2:3000";
    private static final double VALOR_CONSULTA = 250.00;
    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");

    private final OkHttpClient httpClient = new OkHttpClient();
    private FirebaseFirestore db;
    private ListenerRegistration listenerPagamento;

    private ImageView imgQrCodePix;
    private TextView txtAvisoComprovante;
    private Button btnConfirmar;

    private TextInputEditText edtNumeroCartao, edtNomeCartao, edtValidadeCartao, edtCvvCartao, edtCpfCartao;
    private Spinner spinnerParcelas;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_pagamento);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        db = FirebaseFirestore.getInstance();
        SharedPreferences prefs = getSharedPreferences("AnjosPrefs", MODE_PRIVATE);

        imgQrCodePix = findViewById(R.id.imgQrCodePix);
        ImageButton btnVoltar = findViewById(R.id.btnVoltarPagamento);
        btnVoltar.setOnClickListener(v -> finish());

        TextView txtResumoEspecialidade = findViewById(R.id.txtResumoEspecialidade);
        TextView txtResumoDataHora = findViewById(R.id.txtResumoDataHora);
        TextView txtValorTotal = findViewById(R.id.txtValorTotal);
        txtAvisoComprovante = findViewById(R.id.txtAvisoComprovante);

        edtNumeroCartao = findViewById(R.id.edtNumeroCartao);
        edtNomeCartao = findViewById(R.id.edtNomeCartao);
        edtValidadeCartao = findViewById(R.id.edtValidadeCartao);
        edtCvvCartao = findViewById(R.id.edtCvvCartao);
        edtCpfCartao = findViewById(R.id.edtCpfCartao);
        spinnerParcelas = findViewById(R.id.spinnerParcelas);

        String[] opcoesParcelas = {
                "1x de R$ 250,00 (à vista)",
                "2x de R$ 125,00",
                "3x de R$ 83,33",
                "4x de R$ 62,50",
                "5x de R$ 50,00",
                "6x de R$ 41,67"
        };
        spinnerParcelas.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, opcoesParcelas));

        String especialidade = prefs.getString("consulta_especialidade", "Clínica Geral");
        String data = prefs.getString("consulta_data", "");
        String horario = prefs.getString("consulta_horario", "");
        String consultaId = getIntent().getStringExtra("CONSULTA_ID");
        if (consultaId == null || consultaId.isEmpty()) {
            consultaId = prefs.getString("consulta_id", "");
        }

        txtResumoEspecialidade.setText("Especialidade: " + especialidade);
        txtResumoDataHora.setText("Data: " + data + " • " + horario);
        txtValorTotal.setText("R$ 250,00");

        RadioGroup rgFormaPagamento = findViewById(R.id.rgFormaPagamento);
        LinearLayout layoutDadosCartao = findViewById(R.id.layoutDadosCartao);
        MaterialCardView cardInfoPix = findViewById(R.id.cardInfoPix);

        rgFormaPagamento.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.rbPix) {
                cardInfoPix.setVisibility(View.VISIBLE);
                layoutDadosCartao.setVisibility(View.GONE);
            } else if (checkedId == R.id.rbCartao) {
                cardInfoPix.setVisibility(View.GONE);
                layoutDadosCartao.setVisibility(View.VISIBLE);
                imgQrCodePix.setVisibility(View.GONE);
                txtAvisoComprovante.setVisibility(View.GONE);
            } else if (checkedId == R.id.rbPresencial) {
                cardInfoPix.setVisibility(View.GONE);
                layoutDadosCartao.setVisibility(View.GONE);
                imgQrCodePix.setVisibility(View.GONE);
                txtAvisoComprovante.setVisibility(View.GONE);
            }
        });

        btnConfirmar = findViewById(R.id.btnConfirmarPagamento);
        Button btnCancelar = findViewById(R.id.btnCancelarPagamento);
        btnCancelar.setOnClickListener(v -> finish());

        String finalConsultaId = consultaId;

        btnConfirmar.setOnClickListener(v -> {
            int selecionado = rgFormaPagamento.getCheckedRadioButtonId();

            if (selecionado == R.id.rbPix) {
                salvarPagamento(prefs, finalConsultaId, "Pix", "Aguardando Pix");

                if (!BACKEND_URL.isEmpty()) {
                    criarPixMercadoPago(finalConsultaId);
                } else {
                    gerarPixLocalFallback();
                }

                escutarConfirmacaoPagamento(finalConsultaId);

            } else if (selecionado == R.id.rbCartao) {
                pagarComCartaoMercadoPago(prefs, finalConsultaId);

            } else {
                salvarPagamento(prefs, finalConsultaId, "Pagar na unidade", "Pendente na unidade");
                Toast.makeText(this, "Agendamento confirmado! Pagamento na unidade.", Toast.LENGTH_SHORT).show();
                abrirMinhasConsultas();
            }
        });
    }

    private void pagarComCartaoMercadoPago(SharedPreferences prefs, String consultaId) {
        String numero = getText(edtNumeroCartao).replaceAll("\\D", "");
        String nome = getText(edtNomeCartao);
        String validade = getText(edtValidadeCartao).replaceAll("\\D", "");
        String cvv = getText(edtCvvCartao).replaceAll("\\D", "");
        String cpf = getText(edtCpfCartao).replaceAll("\\D", "");
        int parcelas = spinnerParcelas.getSelectedItemPosition() + 1;

        if (numero.length() < 13 || numero.length() > 19) {
            Toast.makeText(this, "Informe um número de cartão válido.", Toast.LENGTH_SHORT).show();
            return;
        }
        if (nome.isEmpty()) {
            Toast.makeText(this, "Informe o nome impresso no cartão.", Toast.LENGTH_SHORT).show();
            return;
        }
        if (validade.length() != 4) {
            Toast.makeText(this, "Informe a validade no formato MMAA.", Toast.LENGTH_SHORT).show();
            return;
        }
        if (cvv.length() < 3 || cvv.length() > 4) {
            Toast.makeText(this, "Informe um CVV válido.", Toast.LENGTH_SHORT).show();
            return;
        }
        if (cpf.length() != 11) {
            Toast.makeText(this, "Informe um CPF válido (11 dígitos).", Toast.LENGTH_SHORT).show();
            return;
        }

        if (BACKEND_URL.isEmpty()) {
            Toast.makeText(this, "Configure a BACKEND_URL para processar pagamentos com cartão.", Toast.LENGTH_LONG).show();
            return;
        }

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        String email = (user != null && user.getEmail() != null) ? user.getEmail() : "paciente@anjosdasaude.com";

        btnConfirmar.setEnabled(false);

        try {
            String mes = validade.substring(0, 2);
            String ano = "20" + validade.substring(2, 4);

            JSONObject bodyJson = new JSONObject();
            bodyJson.put("consultaId", consultaId);
            bodyJson.put("valor", VALOR_CONSULTA);
            bodyJson.put("descricao", "Consulta Clínica - App Anjos da Saúde");
            bodyJson.put("email", email);
            bodyJson.put("metodo", "cartao");
            bodyJson.put("parcelas", parcelas);
            bodyJson.put("cardNumber", numero);
            bodyJson.put("cardholderName", nome);
            bodyJson.put("expirationMonth", mes);
            bodyJson.put("expirationYear", ano);
            bodyJson.put("securityCode", cvv);
            bodyJson.put("cpf", cpf);

            RequestBody body = RequestBody.create(bodyJson.toString(), JSON);
            Request request = new Request.Builder()
                    .url(BACKEND_URL + "/criar-pagamento")
                    .post(body)
                    .build();

            httpClient.newCall(request).enqueue(new Callback() {
                @Override
                public void onFailure(Call call, IOException e) {
                    runOnUiThread(() -> {
                        btnConfirmar.setEnabled(true);
                        Toast.makeText(Pagamento.this, "Erro ao conectar com servidor de pagamento.", Toast.LENGTH_LONG).show();
                    });
                }

                @Override
                public void onResponse(Call call, Response response) throws IOException {
                    String respStr = response.body() != null ? response.body().string() : "";
                    runOnUiThread(() -> {
                        btnConfirmar.setEnabled(true);
                        if (!response.isSuccessful()) {
                            Toast.makeText(Pagamento.this, "Pagamento recusado ou erro no servidor.", Toast.LENGTH_LONG).show();
                            return;
                        }
                        try {
                            JSONObject json = new JSONObject(respStr);
                            String status = json.optString("status", "");
                            if ("approved".equalsIgnoreCase(status)) {
                                salvarPagamento(prefs, consultaId, "Cartão", "pago");
                                Toast.makeText(Pagamento.this, "Pagamento aprovado! Consulta confirmada.", Toast.LENGTH_LONG).show();
                                abrirMinhasConsultas();
                            } else {
                                Toast.makeText(Pagamento.this, "Status do pagamento: " + status, Toast.LENGTH_LONG).show();
                            }
                        } catch (Exception ex) {
                            Toast.makeText(Pagamento.this, "Resposta inválida do servidor.", Toast.LENGTH_SHORT).show();
                        }
                    });
                }
            });
        } catch (Exception e) {
            btnConfirmar.setEnabled(true);
            Toast.makeText(this, "Erro ao montar dados do cartão.", Toast.LENGTH_SHORT).show();
        }
    }

    private String getText(TextInputEditText edt) {
        return edt.getText() != null ? edt.getText().toString().trim() : "";
    }

    private void criarPixMercadoPago(String consultaId) {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        String email = (user != null && user.getEmail() != null) ? user.getEmail() : "paciente@anjosdasaude.com";

        btnConfirmar.setEnabled(false);

        try {
            JSONObject bodyJson = new JSONObject();
            bodyJson.put("consultaId", consultaId);
            bodyJson.put("valor", VALOR_CONSULTA);
            bodyJson.put("descricao", "Consulta Clínica - App Anjos da Saúde");
            bodyJson.put("email", email);
            bodyJson.put("metodo", "pix");

            RequestBody body = RequestBody.create(bodyJson.toString(), JSON);
            Request request = new Request.Builder()
                    .url(BACKEND_URL + "/criar-pagamento")
                    .post(body)
                    .build();

            httpClient.newCall(request).enqueue(new Callback() {
                @Override
                public void onFailure(Call call, IOException e) {
                    runOnUiThread(() -> {
                        btnConfirmar.setEnabled(true);
                        Toast.makeText(Pagamento.this, "Erro ao conectar com servidor de pagamento.", Toast.LENGTH_LONG).show();
                    });
                }

                @Override
                public void onResponse(Call call, Response response) throws IOException {
                    String respStr = response.body() != null ? response.body().string() : "";
                    runOnUiThread(() -> {
                        btnConfirmar.setEnabled(true);
                        if (!response.isSuccessful()) {
                            Toast.makeText(Pagamento.this, "Erro ao gerar Pix no Mercado Pago.", Toast.LENGTH_LONG).show();
                            return;
                        }
                        try {
                            JSONObject json = new JSONObject(respStr);
                            String qrCodeCopiaECola = json.optString("qr_code", "");
                            if (!qrCodeCopiaECola.isEmpty()) {
                                exibirQrCodeECopiar(qrCodeCopiaECola, "Pix Mercado Pago gerado e copiado! Aguardando confirmação...");
                            } else {
                                Toast.makeText(Pagamento.this, "QR Code não retornado pelo servidor.", Toast.LENGTH_SHORT).show();
                            }
                        } catch (Exception ex) {
                            Toast.makeText(Pagamento.this, "Resposta inválida do servidor.", Toast.LENGTH_SHORT).show();
                        }
                    });
                }
            });
        } catch (Exception e) {
            btnConfirmar.setEnabled(true);
            Toast.makeText(this, "Erro ao montar requisição de pagamento.", Toast.LENGTH_SHORT).show();
        }
    }

    private void gerarPixLocalFallback() {
        String chaveAleatoria = "3e4e10f0-e6ba-420d-a4d5-d9029f284ec3";
        String payloadPix = Pix.gerarPayloadPix(
                chaveAleatoria,
                "ANJOS DA SAUDE",
                "FRANCO DA ROCHA",
                VALOR_CONSULTA,
                "ANJOS01"
        );
        txtAvisoComprovante.setVisibility(View.VISIBLE);
        exibirQrCodeECopiar(payloadPix, "QR Code gerado e código Pix copiado! Envie o comprovante para (11) 94495-6265.");
    }

    private void exibirQrCodeECopiar(String payload, String mensagemToast) {
        try {
            BarcodeEncoder encoder = new BarcodeEncoder();
            Bitmap bitmap = encoder.encodeBitmap(payload, BarcodeFormat.QR_CODE, 500, 500);
            imgQrCodePix.setImageBitmap(bitmap);
            imgQrCodePix.setVisibility(View.VISIBLE);
        } catch (WriterException e) {
            e.printStackTrace();
            Toast.makeText(this, "Erro ao gerar QR Code", Toast.LENGTH_SHORT).show();
        }

        ClipboardManager clipboard = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("Pix Copia e Cola", payload);
        clipboard.setPrimaryClip(clip);

        Toast.makeText(this, mensagemToast, Toast.LENGTH_LONG).show();
    }

    private void escutarConfirmacaoPagamento(String consultaId) {
        if (consultaId == null || consultaId.isEmpty()) return;

        if (listenerPagamento != null) listenerPagamento.remove();

        listenerPagamento = db.collection("consultas").document(consultaId)
                .addSnapshotListener((doc, e) -> {
                    if (e != null || doc == null || !doc.exists()) return;

                    String statusPag = doc.getString("pagamentoStatus");
                    if ("pago".equalsIgnoreCase(statusPag) || "approved".equalsIgnoreCase(statusPag)) {
                        Toast.makeText(this, "Pagamento aprovado! Consulta confirmada.", Toast.LENGTH_LONG).show();
                        abrirMinhasConsultas();
                    }
                });
    }

    private void salvarPagamento(SharedPreferences prefs, String consultaId, String forma, String status) {
        prefs.edit()
                .putString("consulta_forma_pagamento", forma)
                .putString("consulta_status_pagamento", status)
                .putBoolean("tem_consulta", true)
                .putString("consulta_status", "pago".equalsIgnoreCase(status) ? "Agendado" : "Pendente")
                .apply();

        if (consultaId != null && !consultaId.isEmpty()) {
            Map<String, Object> dados = new HashMap<>();
            dados.put("formaPagamento", forma);
            dados.put("pagamentoStatus", status);
            if ("pago".equalsIgnoreCase(status)) {
                dados.put("status", "Agendado");
            }
            db.collection("consultas").document(consultaId).update(dados);
        }
    }

    private void abrirMinhasConsultas() {
        Intent intent = new Intent(Pagamento.this, MinhasConsultas.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (listenerPagamento != null) {
            listenerPagamento.remove();
        }
    }
}