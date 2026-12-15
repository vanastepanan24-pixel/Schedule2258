package ru.schedule2258;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;

public class ScheduleNotifications {

    private static final String[][] TIMES = {
        {"08:00","09:20","09:35","10:55","11:10","12:30","13:40","15:00","15:15","16:35","16:50","18:10"},
        {"08:00","09:20","09:35","10:55","11:10","12:30","13:40","15:00","15:15","16:35","16:50","18:10"},
        {"08:00","09:30","09:45","11:15","11:30","13:00","13:15","14:45","15:00","16:30","16:40","18:10"},
        {"08:00","09:30","09:45","11:15","11:30","13:00","13:15","14:45","15:00","16:30","16:40","18:10"},
        {"08:00","09:30","09:45","11:15","11:30","13:00","13:15","14:45","15:00","16:30","16:40","18:10"},
        {"08:00","09:20","09:30","10:50","11:00","12:20","12:30","13:50","14:00","15:20","15:30","16:50"}
    };

    public static void schedule(Context context) {

        AlarmManager alarm = (AlarmManager)
                context.getSystemService(Context.ALARM_SERVICE);

        LocalDate today = LocalDate.now();
        long now = System.currentTimeMillis();

        for (int offset = 0; offset < 14; offset++) {

            LocalDate date = today.plusDays(offset);
            int day = date.getDayOfWeek().getValue() - 1;

            if (day < 0 || day > 5) continue;

            for (int lesson = 0; lesson < 6; lesson++) {

                String subject =
                        ScheduleData.getSubject(date, day, lesson);

                if (subject == null || subject.isEmpty()) continue;

                LocalTime start = LocalTime.parse(
                        TIMES[day][lesson * 2]
                );

                LocalDateTime notificationTime =
                        LocalDateTime.of(date, start).minusMinutes(5);

                long trigger = notificationTime
                        .atZone(ZoneId.systemDefault())
                        .toInstant()
                        .toEpochMilli();

                if (trigger <= now) continue;

                String room =
                        ScheduleData.getRoom(date, day, lesson);

                String week =
                        ScheduleData.isWeekB(date) ? "Неделя Б" : "Неделя А";

                Intent intent = new Intent(
                        context, NotificationReceiver.class);

                intent.putExtra("subject", subject);
                intent.putExtra("time",
                        TIMES[day][lesson * 2] + "–" +
                        TIMES[day][lesson * 2 + 1]);
                intent.putExtra("room", room);
                intent.putExtra("week", week);
                intent.putExtra("lesson", lesson + 1);

                int requestCode =
                        date.getYear() * 100000
                        + date.getDayOfYear() * 10
                        + lesson;

                PendingIntent pi = PendingIntent.getBroadcast(
                        context,
                        requestCode,
                        intent,
                        PendingIntent.FLAG_UPDATE_CURRENT
                        | PendingIntent.FLAG_IMMUTABLE
                );

                try {
                    if (Build.VERSION.SDK_INT >= 31
                            && !alarm.canScheduleExactAlarms()) {
                        alarm.setAndAllowWhileIdle(
                                AlarmManager.RTC_WAKEUP, trigger, pi);
                    } else {
                        alarm.setExactAndAllowWhileIdle(
                                AlarmManager.RTC_WAKEUP, trigger, pi);
                    }
                } catch (SecurityException e) {
                    alarm.setAndAllowWhileIdle(
                            AlarmManager.RTC_WAKEUP, trigger, pi);
                }
            }
        }
    }
}
