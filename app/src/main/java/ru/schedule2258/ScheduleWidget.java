package ru.schedule2258;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.os.Build;
import android.widget.RemoteViews;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Duration;
import java.time.temporal.ChronoUnit;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class ScheduleWidget extends AppWidgetProvider {

    private static final String ACTION_TICK =
            "ru.schedule2258.WIDGET_TICK";

    private static final long UPDATE_INTERVAL = 15000L;

    private static final String[][] TIMES = {
        {"08:00","09:20","09:35","10:55","11:10","12:30","13:40","15:00","15:15","16:35","16:50","18:10"},
        {"08:00","09:20","09:35","10:55","11:10","12:30","13:40","15:00","15:15","16:35","16:50","18:10"},
        {"08:00","09:30","09:45","11:15","11:30","13:00","13:15","14:45","15:00","16:30","16:40","18:10"},
        {"08:00","09:30","09:45","11:15","11:30","13:00","13:15","14:45","15:00","16:30","16:40","18:10"},
        {"08:00","09:30","09:45","11:15","11:30","13:00","13:15","14:45","15:00","16:30","16:40","18:10"},
        {"08:00","09:20","09:30","10:50","11:00","12:20","12:30","13:50","14:00","15:20","15:30","16:50"}
    };

    private static final String[] DAYS = {
        "ПОНЕДЕЛЬНИК","ВТОРНИК","СРЕДА","ЧЕТВЕРГ",
        "ПЯТНИЦА","СУББОТА","ВОСКРЕСЕНЬЕ"
    };

    @Override
    public void onEnabled(Context c) {
        scheduleUpdates(c);
    }

    @Override
    public void onDisabled(Context c) {
        cancelUpdates(c);
    }

    @Override
    public void onUpdate(Context c, AppWidgetManager m, int[] ids) {
        for (int id : ids) {
            updateOne(c, m, id);
        }
        scheduleUpdates(c);
    }

    @Override
    public void onReceive(Context c, Intent intent) {
        super.onReceive(c, intent);

        if (ACTION_TICK.equals(intent.getAction())) {
            AppWidgetManager manager =
                    AppWidgetManager.getInstance(c);

            int[] ids = manager.getAppWidgetIds(
                    new ComponentName(c, ScheduleWidget.class)
            );

            for (int id : ids) {
                updateOne(c, manager, id);
            }
        }
    }

    private static void scheduleUpdates(Context c) {
        AlarmManager alarm =
                (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);

        Intent intent = new Intent(c, ScheduleWidget.class);
        intent.setAction(ACTION_TICK);

        PendingIntent pi = PendingIntent.getBroadcast(
                c, 100, intent,
                PendingIntent.FLAG_UPDATE_CURRENT |
                PendingIntent.FLAG_IMMUTABLE
        );

        alarm.cancel(pi);

        long first = System.currentTimeMillis() + UPDATE_INTERVAL;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            alarm.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    first,
                    pi
            );
        } else {
            alarm.setExact(
                    AlarmManager.RTC_WAKEUP,
                    first,
                    pi
            );
        }
    }

    private static void cancelUpdates(Context c) {
        AlarmManager alarm =
                (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);

        Intent intent = new Intent(c, ScheduleWidget.class);
        intent.setAction(ACTION_TICK);

        PendingIntent pi = PendingIntent.getBroadcast(
                c, 100, intent,
                PendingIntent.FLAG_UPDATE_CURRENT |
                PendingIntent.FLAG_IMMUTABLE
        );

        alarm.cancel(pi);
    }

    static void updateOne(
            Context c,
            AppWidgetManager manager,
            int id
    ) {

        RemoteViews v = new RemoteViews(
                c.getPackageName(),
                R.layout.widget_schedule
        );

        LocalDateTime now = LocalDateTime.now();
        LocalDate today = now.toLocalDate();

        int day = today.getDayOfWeek().getValue() - 1;

        SharedPreferences prefs =
                c.getSharedPreferences(
                        "widget",
                        Context.MODE_PRIVATE
                );

        boolean weekB = ScheduleData.isWeekB(today);

        v.setTextViewText(
                R.id.widgetDay,
                "ГРУППА 2258 • НЕДЕЛЯ " +
                (weekB ? "Б" : "А") + " • " + DAYS[day]
        );

        v.setTextColor(
                R.id.widgetDay,
                prefs.getInt("dayColor", Color.rgb(255,77,141))
        );

        v.setTextColor(
                R.id.widgetSubject,
                prefs.getInt("subjectColor", Color.WHITE)
        );

        v.setTextColor(
                R.id.widgetTime,
                prefs.getInt("timeColor", Color.rgb(68,190,125))
        );

        v.setTextColor(
                R.id.widgetRoom,
                prefs.getInt("roomColor", Color.rgb(70,145,255))
        );

        v.setTextColor(
                R.id.widgetCountdown,
                prefs.getInt(
                        "countdownColor",
                        prefs.getInt("extraColor", Color.LTGRAY)
                )
        );

        v.setTextColor(
                R.id.widgetNext,
                prefs.getInt(
                        "nextColor",
                        prefs.getInt("extraColor", Color.LTGRAY)
                )
        );

        v.setViewVisibility(
                R.id.widgetProgressContainer,
                android.view.View.GONE
        );

        int current = -1;
        int next = -1;

        LocalDateTime currentTime = now;

        if (day != 6) {
            for (int i = 0; i < 6; i++) {

                String name =
                        ScheduleData.getSubject(today, day, i);

                if (name == null || name.isEmpty()) {
                    continue;
                }

                LocalDateTime start =
                        today.atTime(
                                Integer.parseInt(TIMES[day][i * 2].substring(0, 2)),
                                Integer.parseInt(TIMES[day][i * 2].substring(3, 5))
                        );

                LocalDateTime end =
                        today.atTime(
                                Integer.parseInt(TIMES[day][i * 2 + 1].substring(0, 2)),
                                Integer.parseInt(TIMES[day][i * 2 + 1].substring(3, 5))
                        );

                if (!currentTime.isBefore(start)
                        && currentTime.isBefore(end)) {
                    current = i;
                    break;
                }

                if (currentTime.isBefore(start) && next == -1) {
                    next = i;
                }
            }
        }

        if (current >= 0) {

            String name =
                    ScheduleData.getSubject(today, day, current);

            String room =
                    ScheduleData.getRoom(today, day, current);

            int start = toMinutes(TIMES[day][current * 2]);
            int end = toMinutes(TIMES[day][current * 2 + 1]);

            LocalDateTime endTime = today.atTime(
                    end / 60,
                    end % 60
            );

            long remainingSeconds = Math.max(
                    0,
                    Duration.between(now, endTime).getSeconds()
            );

            int remainingMinutes =
                    (int) (remainingSeconds / 60);

            int nowMinutes =
                    now.getHour() * 60 + now.getMinute();

            v.setTextViewText(
                    R.id.widgetSubject,
                    name
            );

            v.setTextViewText(
                    R.id.widgetTime,
                    (current + 1) + "-я пара • " +
                    TIMES[day][current * 2] + "–" +
                    TIMES[day][current * 2 + 1]
            );

            v.setTextViewText(
                    R.id.widgetRoom,
                    "Кабинет: " + room
            );

            v.setTextViewText(
                    R.id.widgetCountdown,
                    "До конца пары: " +
                    formatTimeSeconds(remainingSeconds)
            );

            int nextLesson = -1;

            for (int i = current + 1; i < 6; i++) {
                String subject =
                        ScheduleData.getSubject(today, day, i);

                if (subject != null && !subject.isEmpty()) {
                    nextLesson = i;
                    break;
                }
            }

            if (nextLesson >= 0) {
                v.setTextViewText(
                        R.id.widgetNext,
                        "Следующая: " +
                        ScheduleData.getSubject(today, day, nextLesson) +
                        " • " + TIMES[day][nextLesson * 2]
                );
            } else {
                v.setTextViewText(
                        R.id.widgetNext,
                        "Больше пар сегодня нет"
                );
            }

            showProgress(
                    c, v, remainingSeconds,
                    start, end, nowMinutes, prefs
            );

        } else {

            int futureDay = -1;
            int futureLesson = -1;
            LocalDate futureDate = null;

            for (int offset = 0;
                    offset < 14 && futureLesson == -1;
                    offset++) {

                LocalDate date = today.plusDays(offset);

                int searchDay =
                        date.getDayOfWeek().getValue() - 1;

                if (searchDay == 6) {
                    continue;
                }

                for (int i = 0; i < 6; i++) {

                    String name =
                            ScheduleData.getSubject(date, searchDay, i);

                    if (name == null || name.isEmpty()) {
                        continue;
                    }

                    LocalDateTime start =
                            date.atTime(
                                    Integer.parseInt(TIMES[searchDay][i * 2].substring(0, 2)),
                                    Integer.parseInt(TIMES[searchDay][i * 2].substring(3, 5))
                            );

                    if (!start.isAfter(currentTime)) {
                        continue;
                    }

                    futureDay = searchDay;
                    futureLesson = i;
                    futureDate = date;
                    break;
                }
            }

            if (futureLesson >= 0) {

                String name =
                        ScheduleData.getSubject(
                                futureDate,
                                futureDay,
                                futureLesson
                        );

                String room =
                        ScheduleData.getRoom(
                                futureDate,
                                futureDay,
                                futureLesson
                        );

                LocalDateTime start =
                        futureDate.atTime(
                                Integer.parseInt(TIMES[futureDay][futureLesson * 2].substring(0, 2)),
                                Integer.parseInt(TIMES[futureDay][futureLesson * 2].substring(3, 5))
                        );

                long remaining =
                        Math.max(0, Duration.between(now, start).getSeconds());

                long daysBetween =
                        ChronoUnit.DAYS.between(today, futureDate);

                v.setTextViewText(
                        R.id.widgetSubject,
                        "Следующая пара: " + name
                );

                String dateLabel = daysBetween == 0
                        ? ""
                        : " • " + DAYS[futureDay] + " " +
                        futureDate.format(
                                DateTimeFormatter.ofPattern("dd.MM")
                        );

                v.setTextViewText(
                        R.id.widgetTime,
                        (futureLesson + 1) + "-я пара • " +
                        TIMES[futureDay][futureLesson * 2] + "–" +
                        TIMES[futureDay][futureLesson * 2 + 1] +
                        dateLabel
                );

                v.setTextViewText(
                        R.id.widgetRoom,
                        "Кабинет: " + room
                );

                v.setTextViewText(
                        R.id.widgetCountdown,
                        "До начала: " +
                        formatTimeSeconds(remaining)
                );

                v.setTextViewText(
                        R.id.widgetNext,
                        "Группа 2258"
                );

            } else {

                v.setTextViewText(
                        R.id.widgetSubject,
                        "Расписание не найдено"
                );

                v.setTextViewText(R.id.widgetTime, "");
                v.setTextViewText(R.id.widgetRoom, "");
                v.setTextViewText(R.id.widgetCountdown, "");
                v.setTextViewText(R.id.widgetNext, "");
            }
        }

        Intent intent = new Intent(c, MainActivity.class);

        PendingIntent pi = PendingIntent.getActivity(
                c, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT |
                PendingIntent.FLAG_IMMUTABLE
        );

        v.setOnClickPendingIntent(R.id.widgetRoot, pi);

        manager.updateAppWidget(id, v);
    }

    private static void showProgress(
            Context c,
            RemoteViews v,
            long remainingSeconds,
            int start,
            int end,
            int now,
            SharedPreferences prefs
    ) {

        if (end <= start) {
            return;
        }

        float totalSeconds = (end - start) * 60f;

        float progress =
                remainingSeconds / totalSeconds;

        progress = Math.max(0f, Math.min(1f, progress));

        int color = prefs.getInt(
                "progressColor",
                Color.rgb(80,180,255)
        );

        Bitmap bitmap = Bitmap.createBitmap(
                200, 200, Bitmap.Config.ARGB_8888
        );

        Canvas canvas = new Canvas(bitmap);

        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(21f);
        paint.setStrokeCap(Paint.Cap.ROUND);

        RectF rect = new RectF(22, 22, 178, 178);

        paint.setColor(Color.rgb(65,65,65));
        canvas.drawArc(rect, -90, 360, false, paint);

        paint.setColor(color);
        canvas.drawArc(
                rect,
                -90,
                -360f * progress,
                false,
                paint
        );

        v.setImageViewBitmap(
                R.id.widgetProgress,
                bitmap
        );

        v.setTextViewText(
                R.id.widgetProgressText,
                formatClock(remainingSeconds)
        );

        v.setViewVisibility(
                R.id.widgetProgressContainer,
                android.view.View.VISIBLE
        );
    }

    private static int toMinutes(String time) {
        String[] p = time.split(":");

        return Integer.parseInt(p[0]) * 60 +
                Integer.parseInt(p[1]);
    }

    private static String formatTimeSeconds(long seconds) {
        long h = seconds / 3600;
        long m = (seconds % 3600) / 60;
        long s = seconds % 60;

        if (h > 0) {
            return String.format(
                    Locale.getDefault(),
                    "%d ч %d мин %02d сек",
                    h, m, s
            );
        }

        if (m > 0) {
            return String.format(
                    Locale.getDefault(),
                    "%d мин %02d сек",
                    m, s
            );
        }

        return String.format(
                Locale.getDefault(),
                "%d сек",
                s
        );
    }

    private static String formatClock(long seconds) {
        long h = seconds / 3600;
        long m = (seconds % 3600) / 60;
        long s = seconds % 60;

        return String.format(
                Locale.getDefault(),
                "%02d:%02d:%02d",
                h, m, s
        );
    }
}
