package com.example.examenut2_cosmanrique;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.example.examenut2_cosmanrique.database.GastroVoteDatabase;
import com.example.examenut2_cosmanrique.database.dao.BarDao;
import com.example.examenut2_cosmanrique.database.dao.ResenaDao;

public class RecordatorioWorker extends Worker {

    public static final String CHANNEL_ID = "canal_gastrovote";

    public RecordatorioWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
    }

    @NonNull
    @Override
    public Result doWork() {
        Context context = getApplicationContext();

        SharedPreferences preferences = context.getSharedPreferences("MisAjustes", Context.MODE_PRIVATE);
        boolean notifEnabled = preferences.getBoolean("notificaciones", true);
        if (!notifEnabled) {
            return Result.success();
        }

        try {
            crearCanalNotificaciones(context);

            GastroVoteDatabase db = GastroVoteDatabase.getInstance(context);
            BarDao barDao = db.barDao();
            ResenaDao resenaDao = db.resenaDao();

            int totalBares = barDao.contarBares();
            int baresResenados = resenaDao.contarBaresDistintosResenados();
            int restantes = totalBares - baresResenados;

            if (restantes > 0) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    if (ContextCompat.checkSelfPermission(context, android.Manifest.permission.POST_NOTIFICATIONS)
                            != PackageManager.PERMISSION_GRANTED) {
                        return Result.success();
                    }
                }

                String mensaje = "Te quedan " + restantes + " bares de la ruta. ¡Ánimo!";
                NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                        .setSmallIcon(R.drawable.icono_gastrovote)
                        .setContentTitle("Recordatorio GastroVote")
                        .setContentText(mensaje)
                        .setStyle(new NotificationCompat.BigTextStyle().bigText(mensaje))
                        .setPriority(NotificationCompat.PRIORITY_HIGH)
                        .setAutoCancel(true);

                NotificationManagerCompat notificationManager = NotificationManagerCompat.from(context);
                notificationManager.notify(1001, builder.build());
            }

            return Result.success();
        } catch (Exception e) {
            e.printStackTrace();
            return Result.failure();
        }
    }

    private void crearCanalNotificaciones(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            CharSequence name = "Canal GastroVote";
            String description = "Notificaciones de la ruta de la tapa";
            int importance = NotificationManager.IMPORTANCE_HIGH;

            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, name, importance);
            channel.setDescription(description);

            NotificationManager notificationManager = context.getSystemService(NotificationManager.class);
            if (notificationManager != null) {
                notificationManager.createNotificationChannel(channel);
            }
        }
    }
}
