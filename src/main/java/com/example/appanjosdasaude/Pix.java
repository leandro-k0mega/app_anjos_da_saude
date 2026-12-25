package com.example.appanjosdasaude;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

public class Pix {
    public static String gerarPayloadPix(String chavePix, String nomeRecebedor, String cidade, double valor, String txId) {
        String nome = nomeRecebedor.length() > 25 ? nomeRecebedor.substring(0, 25) : nomeRecebedor;
        String cid = cidade.length() > 15 ? cidade.substring(0, 15) : cidade;
        String valorStr = String.format(Locale.US, "%.2f", valor);

        String merchantAccountInfo = formatField("00", "br.gov.bcb.pix")
                + formatField("01", chavePix);

        String additionalDataField = formatField("05", (txId == null || txId.isEmpty()) ? "***" : txId);

        String payload = formatField("00", "01")
                + formatField("26", merchantAccountInfo)
                + formatField("52", "0000")
                + formatField("53", "986")
                + formatField("54", valorStr)
                + formatField("58", "BR")
                + formatField("59", nome)
                + formatField("60", cid)
                + formatField("62", additionalDataField)
                + "6304";

        return payload + calcularCRC16(payload);
    }

    private static String formatField(String id, String value) {
        return id + String.format(Locale.US, "%02d", value.length()) + value;
    }

    private static String calcularCRC16(String payload) {
        int crc = 0xFFFF;
        int polynomial = 0x1021;

        byte[] bytes = payload.getBytes(StandardCharsets.UTF_8);
        for (byte b : bytes) {
            for (int i = 0; i < 8; i++) {
                boolean bit = ((b >> (7 - i) & 1) == 1);
                boolean c15 = ((crc >> 15 & 1) == 1);
                crc <<= 1;
                if (c15 ^ bit) {
                    crc ^= polynomial;
                }
            }
        }
        crc &= 0xFFFF;
        return String.format(Locale.US, "%04X", crc);
    }
}
