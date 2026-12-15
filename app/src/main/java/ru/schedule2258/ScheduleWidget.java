package ru.schedule2258;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.widget.RemoteViews;

import java.util.Calendar;
import java.util.Locale;

public class ScheduleWidget extends AppWidgetProvider {

private static final String ACTION_TICK = "ru.schedule2258.WIDGET_TICK";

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
    for (int id : ids) updateOne(c, m, id);
    scheduleUpdates(c);
}

@Override
public void onReceive(Context c, Intent intent) {
    super.onReceive(c, intent);

    if (ACTION_TICK.equals(intent.getAction())) {
        AppWidgetManager manager = AppWidgetManager.getInstance(c);
        int[] ids = manager.getAppWidgetIds(
            new android.content.ComponentName(c, ScheduleWidget.class)
        );

        for (int id : ids) updateOne(c, manager, id);
    }
}

private static void scheduleUpdates(Context c) {
    AlarmManager alarm = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
    Intent intent = new Intent(c, ScheduleWidget.class);
    intent.setAction(ACTION_TICK);

    PendingIntent pi = PendingIntent.getBroadcast(
        c, 100, intent,
        PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
    );

    alarm.setInexactRepeating(
        AlarmManager.RTC,
        System.currentTimeMillis() + 60000,
        60000,
        pi
    );
}

private static void cancelUpdates(Context c) {
    AlarmManager alarm = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
    Intent intent = new Intent(c, ScheduleWidget.class);
    intent.setAction(ACTION_TICK);

    PendingIntent pi = PendingIntent.getBroadcast(
        c, 100, intent,
        PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
    );

    alarm.cancel(pi);
}

static void updateOne(Context c, AppWidgetManager manager, int id) {

    RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.widget_schedule);

    Calendar now = Calendar.getInstance();
    int dow = now.get(Calendar.DAY_OF_WEEK);
    int day = dow == Calendar.SUNDAY ? 6 : dow - Calendar.MONDAY;

    int minutes = now.get(Calendar.HOUR_OF_DAY) * 60
            + now.get(Calendar.MINUTE);

    SharedPreferences prefs =
            c.getSharedPreferences("widget", Context.MODE_PRIVATE);

    boolean weekB = ScheduleData.isWeekB();

    v.setTextViewText(
        R.id.widgetDay,
        "ГРУППА 2258 • НЕДЕЛЯ " + (weekB ? "Б" : "А") + " • " + DAYS[day]
    );

    v.setTextColor(R.id.widgetDay,
        prefs.getInt("dayColor", Color.rgb(255,77,141)));
    v.setTextColor(R.id.widgetSubject,
        prefs.getInt("subjectColor", Color.WHITE));
    v.setTextColor(R.id.widgetTime,
        prefs.getInt("timeColor", Color.rgb(68,190,125)));
    v.setTextColor(R.id.widgetRoom,
        prefs.getInt("roomColor", Color.rgb(70,145,255)));
    v.setTextColor(R.id.widgetCountdown,
        prefs.getInt("countdownColor", prefs.getInt("extraColor", Color.LTGRAY)));
    v.setTextColor(R.id.widgetNext,
        prefs.getInt("nextColor", prefs.getInt("extraColor", Color.LTGRAY)));

    v.setViewVisibility(R.id.widgetProgressContainer, android.view.View.GONE);

    if (day == 6) {
        v.setTextViewText(R.id.widgetSubject, "Сегодня выходной");
        v.setTextViewText(R.id.widgetTime, "");
        v.setTextViewText(R.id.widgetRoom, "Занятий нет");
        v.setTextViewText(R.id.widgetCountdown, "Отдыхай!");
        v.setTextViewText(R.id.widgetNext, "Группа 2258");

    } else {

        int current = -1;
        int next = -1;
        int firstStart = -1;
        int lastEnd = -1;
        int previousEnd = -1;

        for (int i = 0; i < 6; i++) {

            String name = ScheduleData.getSubject(day, i);
            if (name == null || name.isEmpty()) continue;

            int start = toMinutes(TIMES[day][i * 2]);
            int end = toMinutes(TIMES[day][i * 2 + 1]);

            if (firstStart == -1) firstStart = start;
            lastEnd = end;

            if (minutes >= start && minutes < end) {
                current = i;
            }

            if (minutes < start && next == -1) {
                next = i;
            }

            if (end <= minutes) {
                previousEnd = end;
            }
        }

        if (current >= 0) {

            String name = ScheduleData.getSubject(day, current);
            String room = ScheduleData.getRoom(day, current);

            int start = toMinutes(TIMES[day][current * 2]);
            int end = toMinutes(TIMES[day][current * 2 + 1]);

            v.setTextViewText(R.id.widgetSubject, name);
            v.setTextViewText(R.id.widgetTime,
                (current + 1) + "-я пара • " +
                TIMES[day][current * 2] + "–" +
                TIMES[day][current * 2 + 1]);

            v.setTextViewText(R.id.widgetRoom, "Кабинет: " + room);
            v.setTextViewText(R.id.widgetCountdown,
                "До конца пары: " + formatTime(end - minutes));

            if (next >= 0) {
                v.setTextViewText(R.id.widgetNext,
                    "Следующая: " + ScheduleData.getSubject(day, next) +
                    " • " + TIMES[day][next * 2]);
            } else {
                v.setTextViewText(R.id.widgetNext, "Больше пар сегодня нет");
            }

            showProgress(c, v, end - minutes,
                    start, end, minutes, prefs);

        } else if (next >= 0) {

            String name = ScheduleData.getSubject(day, next);
            String room = ScheduleData.getRoom(day, next);

            int start = toMinutes(TIMES[day][next * 2]);

            v.setTextViewText(R.id.widgetSubject, "Следующая пара: " + name);
            v.setTextViewText(R.id.widgetTime,
                (next + 1) + "-я пара • " +
                TIMES[day][next * 2] + "–" +
                TIMES[day][next * 2 + 1]);

            v.setTextViewText(R.id.widgetRoom, "Кабинет: " + room);
            v.setTextViewText(R.id.widgetCountdown,
                "До начала: " + formatTime(start - minutes));
            v.setTextViewText(R.id.widgetNext, "Группа 2258");

            if (firstStart >= 0 && minutes >= firstStart
                    && previousEnd >= 0 && minutes > previousEnd
                    && minutes < start) {

                showProgress(c, v, start - minutes,
                        previousEnd, start, minutes, prefs);
            }

        } else {

            v.setTextViewText(R.id.widgetSubject, "Занятия закончились");
            v.setTextViewText(R.id.widgetTime, "На сегодня пар больше нет.");
            v.setTextViewText(R.id.widgetRoom, "");
            v.setTextViewText(R.id.widgetCountdown, "До завтра!");
            v.setTextViewText(R.id.widgetNext, "Группа 2258");
        }
    }

    Intent intent = new Intent(c, MainActivity.class);
    PendingIntent pi = PendingIntent.getActivity(
        c, 0, intent,
        PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
    );

    v.setOnClickPendingIntent(R.id.widgetRoot, pi);
    manager.updateAppWidget(id, v);
}

private static void showProgress(
        Context c,
        RemoteViews v,
        int remaining,
        int start,
        int end,
        int now,
        SharedPreferences prefs) {

    if (end <= start) return;

    float progress = (float) (now - start) / (end - start);
    progress = Math.max(0f, Math.min(1f, progress));

    int color = prefs.getInt("progressColor", Color.rgb(80,180,255));

    Bitmap bitmap = Bitmap.createBitmap(176, 176, Bitmap.Config.ARGB_8888);
    Canvas canvas = new Canvas(bitmap);

    Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    paint.setStyle(Paint.Style.STROKE);
    paint.setStrokeWidth(21f);
    paint.setStrokeCap(Paint.Cap.ROUND);

    RectF rect = new RectF(12, 12, 164, 164);

    paint.setColor(Color.rgb(65,65,65));
    canvas.drawArc(rect, -90, 360, false, paint);

    paint.setColor(color);
    canvas.drawArc(rect, -90, 360 * progress, false, paint);

    v.setImageViewBitmap(R.id.widgetProgress, bitmap);
    v.setTextViewText(R.id.widgetProgressText, formatClock(remaining));
    v.setViewVisibility(R.id.widgetProgressContainer, android.view.View.VISIBLE);
}

private static int toMinutes(String time) {
    String[] p = time.split(":");
    return Integer.parseInt(p[0]) * 60 + Integer.parseInt(p[1]);
}

private static String formatTime(int minutes) {
    int h = minutes / 60;
    int m = minutes % 60;

    if (h > 0) {
        return String.format(Locale.getDefault(), "%d ч %d мин", h, m);
    }

    return String.format(Locale.getDefault(), "%d мин", m);
}

private static String formatClock(int minutes) {
    return String.format(Locale.getDefault(), "%02d:%02d",
            minutes / 60, minutes % 60);
}

        }
