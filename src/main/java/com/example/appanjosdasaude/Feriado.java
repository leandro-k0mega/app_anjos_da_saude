package com.example.appanjosdasaude;

import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

public class Feriado {
    public static Map<String, String> getFeriadosDoAno(int ano) {
        Map<String, String> feriados = new HashMap<>();
        feriados.put("01/01/" + ano, "Confraternização Universal");
        feriados.put("21/04/" + ano, "Tiradentes");
        feriados.put("01/05/" + ano, "Dia do Trabalhador");
        feriados.put("09/07/" + ano, "Revolução Constitucionalista");
        feriados.put("07/09/" + ano, "Independência do Brasil");
        feriados.put("12/10/" + ano, "Nossa Senhora Aparecida");
        feriados.put("02/11/" + ano, "Finados");
        feriados.put("15/11/" + ano, "Proclamação da República");
        feriados.put("20/11/" + ano, "Consciência Negra");
        feriados.put("25/12/" + ano, "Natal");
        feriados.put("30/11/" + ano, "Aniversário de Franco da Rocha");
        feriados.put("08/12/" + ano, "Nossa Senhora da Conceição");

        feriados.put("30/11/" + ano, "Aniversário de Franco da Rocha");
        feriados.put("08/12/" + ano, "Dia de Nossa Senhora da Conceição (Padroeira)");

        Calendar pascoa = calcularPascoa(ano);
        feriados.put(formatar(pascoa, -2), "Paixão de Cristo (Sexta-feira Santa)");
        feriados.put(formatar(pascoa, 60), "Corpus Christi");

        return feriados;
    }

    public static Map<String, String> getPontosFacultativosDoAno(int ano) {
        Map<String, String> facultativos = new HashMap<>();
        Calendar pascoa = calcularPascoa(ano);

        facultativos.put(formatar(pascoa, -48), "Carnaval (Segunda-feira)");
        facultativos.put(formatar(pascoa, -47), "Carnaval (Terça-feira)");
        facultativos.put(formatar(pascoa, -46), "Quarta-feira de Cinzas (até 12h)");
        facultativos.put("28/10/" + ano, "Dia do Servidor Público");
        facultativos.put("24/12/" + ano, "Véspera de Natal");
        facultativos.put("31/12/" + ano, "Véspera de Ano Novo");

        return facultativos;
    }

    private static Calendar calcularPascoa(int ano) {
        int a = ano % 19;
        int b = ano / 100;
        int c = ano % 100;
        int d = b / 4;
        int e = b % 4;
        int f = (b + 8) / 25;
        int g = (b - f + 1) / 3;
        int h = (19 * a + b - d - g + 15) % 30;
        int i = c / 4;
        int k = c % 4;
        int l = (32 + 2 * e + 2 * i - h - k) % 7;
        int m = (a + 11 * h + 22 * l) / 451;
        int mes = (h + l - 7 * m + 114) / 31; // 1-12
        int dia = ((h + l - 7 * m + 114) % 31) + 1;

        Calendar cal = Calendar.getInstance();
        cal.set(ano, mes - 1, dia);
        return cal;
    }

    private static String formatar(Calendar base, int diasOffset) {
        Calendar c = (Calendar) base.clone();
        c.add(Calendar.DAY_OF_MONTH, diasOffset);
        return String.format("%02d/%02d/%d",
                c.get(Calendar.DAY_OF_MONTH),
                c.get(Calendar.MONTH) + 1,
                c.get(Calendar.YEAR));
    }
}
