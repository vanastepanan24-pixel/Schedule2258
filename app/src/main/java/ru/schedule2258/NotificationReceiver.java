package ru.schedule2258;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.os.Build;

public class NotificationReceiver extends BroadcastReceiver {

    public static final String CHANNEL_ID = "schedule_lessons";
public static void createChannel(Context context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        NotificationManager manager =
                (NotificationManager) context.getSystemService(
                        Context.NOTIFICATION_SERVICE);

        NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID,
                "Напоминания о парах",
                NotificationManager.IMPORTANCE_HIGH
        );

        channel.setDescription("Напоминания за 5 минут до занятий");
        channel.enableVibration(true);
        manager.createNotificationChannel(channel);
    }
}
    @Override
    public void onReceive(Context context, Intent intent) {

        String subject = intent.getStringExtra("subject");
        String time = intent.getStringExtra("time");
        String room = intent.getStringExtra("room");
        String week = intent.getStringExtra("week");
        int lesson = intent.getIntExtra("lesson", 1);

        if (subject == null) subject = "Учебная пара";
        if (time == null) time = "";
        if (room == null) room = "";
        if (week == null) week = "";

        NotificationManager manager =
                (NotificationManager) context.getSystemService(
                        Context.NOTIFICATION_SERVICE
                );

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Напоминания о парах",
                    NotificationManager.IMPORTANCE_HIGH
            );

            channel.setDescription("Напоминания за 5 минут до занятий");
            channel.enableVibration(true);
            manager.createNotificationChannel(channel);
        }

        String title = "🔔 Через 5 минут начнётся пара";

        String details = title
                + "\n\n" + subject
                + "\n◷ " + time
                + "   ·   Кабинет " + room
                + "\n\n" + week
                + "   ·   " + lesson + "-я пара";

        Notification.Builder builder;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            builder = new Notification.Builder(context, CHANNEL_ID);
        } else {
            builder = new Notification.Builder(context);
        }

        builder.setSmallIcon(android.R.drawable.ic_popup_reminder)
                .setContentTitle("Расписание 2258")
                .setContentText(title + " — " + subject)
                .setStyle(new Notification.BigTextStyle().bigText(details))
                .setColor(Color.rgb(180, 180, 180))
                .setAutoCancel(true)
                .setPriority(Notification.PRIORITY_HIGH);

        manager.notify(
                (int) (System.currentTimeMillis() / 1000),
                builder.build()
        );

        // Планируем следующие дни после отправки уведомления.
        ScheduleNotifications.schedule(context);
    }
}
