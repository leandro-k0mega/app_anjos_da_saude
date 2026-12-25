package com.example.appanjosdasaude;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class AgendadorNotificacao {

    public static void agendarLembrete(Context context, String consultaId, String dataStr, String horarioStr) {
        try {
            SimpleDateFormat formato = new SimpleDateFormat(
                    "d 'de' MMMM 'de' yyyy HH:mm",
                    new Locale("pt", "BR")
            );
            Date dataConsulta = formato.parse(dataStr + " " + horarioStr);
            if (dataConsulta == null) return;

            Calendar cal = Calendar.getInstance();
            cal.setTime(dataConsulta);
            cal.add(Calendar.HOUR_OF_DAY, -1);

            long triggerMillis = cal.getTimeInMillis();

            if (triggerMillis <= System.currentTimeMillis()) return;

            Intent intent = new Intent(context, LembreteConsulta.class);
            intent.putExtra("CONSULTA_ID", consultaId);
            intent.putExtra("TITULO", "Sua consulta é em 1 hora!");
            intent.putExtra("MENSAGEM", "Lembrete: " + dataStr + " às " + horarioStr + " com Dra Karina Cristina Gabriel.");

            int requestCode = consultaId.hashCode();
            PendingIntent pendingIntent = PendingIntent.getBroadcast(
                    context,
                    requestCode,
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
            );

            AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
            if (alarmManager != null) {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMillis, pendingIntent);
            }
        } catch (ParseException e) {
            e.printStackTrace();
        }
    }

    public static void cancelarLembrete(Context context, String consultaId) {
        if (consultaId == null || consultaId.isEmpty()) return;

        Intent intent = new Intent(context, LembreteConsulta.class);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context,
                consultaId.hashCode(),
                intent,
                PendingIntent.FLAG_NO_CREATE | PendingIntent.FLAG_IMMUTABLE
        );

        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager != null && pendingIntent != null) {
            alarmManager.cancel(pendingIntent);
        }
    }
}
