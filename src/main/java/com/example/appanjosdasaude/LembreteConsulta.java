package com.example.appanjosdasaude;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;

import androidx.core.app.NotificationCompat;

public class LembreteConsulta extends BroadcastReceiver {

    public static final String CHANNEL_ID = "canal_lembretes_consulta";

    @Override
    public void onReceive(Context context, Intent intent) {
        SharedPreferences prefs = context.getSharedPreferences("AnjosPrefs", Context.MODE_PRIVATE);
        boolean lembretesAtivos = prefs.getBoolean("config_lembretes", true);
        if (!lembretesAtivos) return;

        String titulo = intent.getStringExtra("TITULO");
        String mensagem = intent.getStringExtra("MENSAGEM");
        String consultaId = intent.getStringExtra("CONSULTA_ID");

        if (titulo == null) titulo = "Lembrete de Consulta";
        if (mensagem == null) mensagem = "Você tem uma consulta agendada em breve.";

        NotificationManager manager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Lembretes de Consulta",
                    NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription("Avisos antes do horário da consulta");
            manager.createNotificationChannel(channel);
        }

        Intent abrirIntent = new Intent(context, ConsultaMarcada.class);
        if (consultaId != null && !consultaId.isEmpty()) {
            abrirIntent.putExtra("CONSULTA_ID", consultaId);
        }
        abrirIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);

        int requestCode = (consultaId != null) ? consultaId.hashCode() : (int) System.currentTimeMillis();
        PendingIntent pendingIntent = PendingIntent.getActivity(
                context,
                requestCode,
                abrirIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.icone_principal)
                .setContentTitle(titulo)
                .setContentText(mensagem)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(mensagem))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent);

        manager.notify(requestCode, builder.build());
    }

    public static void mostrarAvisoAgora(Context context, String titulo, String mensagem, String consultaId) {
        SharedPreferences prefs = context.getSharedPreferences("AnjosPrefs", Context.MODE_PRIVATE);
        boolean avisosAtivos = prefs.getBoolean("config_avisos", true);
        if (!avisosAtivos) return;

        NotificationManager manager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Avisos e Lembretes",
                    NotificationManager.IMPORTANCE_HIGH
            );
            manager.createNotificationChannel(channel);
        }

        Intent abrirIntent = new Intent(context, ConsultaMarcada.class);
        if (consultaId != null && !consultaId.isEmpty()) {
            abrirIntent.putExtra("CONSULTA_ID", consultaId);
        }
        abrirIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);

        int requestCode = (consultaId != null) ? consultaId.hashCode() : (int) System.currentTimeMillis();
        PendingIntent pendingIntent = PendingIntent.getActivity(
                context,
                requestCode,
                abrirIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.icone_principal)
                .setContentTitle(titulo)
                .setContentText(mensagem)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(mensagem))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent);

        manager.notify(requestCode, builder.build());
    }
}
