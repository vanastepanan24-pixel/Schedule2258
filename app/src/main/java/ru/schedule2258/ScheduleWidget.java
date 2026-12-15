package ru.schedule2258;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.widget.RemoteViews;

import java.util.Calendar;
import java.util.Locale;

public class ScheduleWidget extends AppWidgetProvider {

    private static final String ACTION_TICK =
            "ru.schedule2258.WIDGET_TICK";

    static class Lesson {
        String name, room;

        Lesson(String name, String room) {
            this.name = name;
            this.room = room;
        }
    }

    private static final Lesson[][] WEEK = {
        {null, null, null, new Lesson("История","221"),
         new Lesson("Математика","308"), new Lesson("Биология","101")},

        {null, null, null, new Lesson("Литература","305"),
         new Lesson("Физика","221"), new Lesson("Химия","307")},

        {null, null, null, new Lesson("Химия","307"),
         new Lesson("ОБиЗР","101"), new Lesson("Иностранный язык","202")},

        {null, null, null, new Lesson("Математика","301"),
         new Lesson("Обществознание","306"), null},

        {new Lesson("Информатика","212"),
         new Lesson("География","104"),
         new Lesson("Русский язык","305"), null, null, null},

        {new Lesson("Литература","221"),
         new Lesson("Физ-ра","спортзал"),
         new Lesson("История","221"),
         new Lesson("Физика","101"),
         new Lesson("Математика","309"), null}
    };

    private static final String[][] TIMES = {
        {"08:00","09:20","09:35","10:55","11:10","12:30",
         "13:40","15:00","15:15","16:35","16:50","18:10"},

        {"08:00","09:20","09:35","10:55","11:10","12:30",
         "13:40","15:00","15:15","16:35","16:50","18:10"},

        {"08:00","09:30","09:45","11:15","11:30","13:00",
         "13:15","14:45","15:00","16:30","16:40","18:10"},

        {"08:00","09:30","09:45","11:15","11:30","13:00",
         "13:15","14:45","15:00","16:30","16:40","18:10"},

        {"08:00","09:30","09:45","11:15","11:30","13:00",
         "13:15","14:45","15:00","16:30","16:40","18:10"},

        {"08:00","09:20","09:30","10:50","11:00","12:20",
         "12:30","13:50","14:00","15:20","15:30","16:50"}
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
            AppWidgetManager manager =
                    AppWidgetManager.getInstance(c);

            int[] ids = manager.getAppWidgetIds(
                    new android.content.ComponentName(
                            c, ScheduleWidget.class));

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

        alarm.setInexactRepeating(
                AlarmManager.RTC,
                System.currentTimeMillis() + 60000,
                60000,
                pi
        );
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

    static void updateOne(Context c, AppWidgetManager manager, int id) {
        RemoteViews v = new RemoteViews(
                c.getPackageName(), R.layout.widget_schedule);

        Calendar now = Calendar.getInstance();

        int dow = now.get(Calendar.DAY_OF_WEEK);
        int day = dow == Calendar.SUNDAY ? 6 : dow - Calendar.MONDAY;

        v.setTextViewText(
                R.id.widgetDay,
                "ГРУППА 2258 • " + DAYS[day]);

        SharedPreferences prefs =
                c.getSharedPreferences("widget", Context.MODE_PRIVATE);

        v.setTextColor(
    R.id.widgetDay,
    prefs.getInt("dayColor", Color.rgb(255,77,141))
);

v.setTextColor(
    R.id.widgetSubject,
    prefs.getInt("subjectColor", Color.WHITE)
);

v.setTextColor(
    R.id.widgetDetails,
    prefs.getInt("timeColor", Color.rgb(68,190,125))
);

v.setTextColor(
    R.id.widgetCountdown,
    prefs.getInt("extraColor", Color.LTGRAY)
);

v.setTextColor(
    R.id.widgetNext,
    prefs.getInt("extraColor", Color.LTGRAY)
);
        if (day == 6) {
            v.setTextViewText(R.id.widgetSubject, "Сегодня выходной");
            v.setTextViewText(R.id.widgetDetails, "Занятий нет");
            v.setTextViewText(R.id.widgetCountdown, "Отдыхай!");
            v.setTextViewText(R.id.widgetNext, "Группа 2258");

        } else {
            int minutes = now.get(Calendar.HOUR_OF_DAY) * 60
                    + now.get(Calendar.MINUTE);

            int current = -1;
            int next = -1;

            for (int i = 0; i < 6; i++) {
                Lesson lesson = WEEK[day][i];

                if (lesson == null) continue;

                int start = toMinutes(TIMES[day][i * 2]);
                int end = toMinutes(TIMES[day][i * 2 + 1]);

                if (minutes >= start && minutes < end) {
                    current = i;
                }

                if (minutes < start && next == -1) {
                    next = i;
                }
            }

            if (current >= 0) {
                Lesson lesson = WEEK[day][current];

                int end = toMinutes(TIMES[day][current * 2 + 1]);

                v.setTextViewText(
                        R.id.widgetSubject,
                        lesson.name);

                v.setTextViewText(
                        R.id.widgetDetails,
                        (current + 1) + "-я пара • " +
                        TIMES[day][current * 2] + "–" +
                        TIMES[day][current * 2 + 1] +
                        " • каб. " + lesson.room);

                v.setTextViewText(
                        R.id.widgetCountdown,
                        "До конца пары: " + formatTime(end - minutes));

                if (next >= 0) {
                    Lesson n = WEEK[day][next];

                    v.setTextViewText(
                            R.id.widgetNext,
                            "Следующая: " + n.name + " • " +
                            TIMES[day][next * 2]);
                } else {
                    v.setTextViewText(
                            R.id.widgetNext,
                            "Больше пар сегодня нет");
                }

            } else if (next >= 0) {
                Lesson lesson = WEEK[day][next];

                int start = toMinutes(TIMES[day][next * 2]);

                v.setTextViewText(
                        R.id.widgetSubject,
                        "Следующая пара: " + lesson.name);

                v.setTextViewText(
                        R.id.widgetDetails,
                        (next + 1) + "-я пара • " +
                        TIMES[day][next * 2] + "–" +
                        TIMES[day][next * 2 + 1] +
                        " • каб. " + lesson.room);

                v.setTextViewText(
                        R.id.widgetCountdown,
                        "До начала: " + formatTime(start - minutes));

                v.setTextViewText(
                        R.id.widgetNext,
                        "Группа 2258");

            } else {
                v.setTextViewText(
                        R.id.widgetSubject, "Занятия закончились");

                v.setTextViewText(
                        R.id.widgetDetails, "На сегодня пар больше нет.");

                v.setTextViewText(
                        R.id.widgetCountdown, "До завтра!");

                v.setTextViewText(
                        R.id.widgetNext, "Группа 2258");
            }
        }

        Intent intent = new Intent(c, MainActivity.class);

        PendingIntent pi = PendingIntent.getActivity(
                c, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT |
                PendingIntent.FLAG_IMMUTABLE);

        v.setOnClickPendingIntent(R.id.widgetRoot, pi);

        manager.updateAppWidget(id, v);
    }

    private static int toMinutes(String time) {
        String[] p = time.split(":");
        return Integer.parseInt(p[0]) * 60 +
                Integer.parseInt(p[1]);
    }

    private static String formatTime(int minutes) {
        int h = minutes / 60;
        int m = minutes % 60;

        if (h > 0) {
            return String.format(Locale.getDefault(),
                    "%d ч %d мин", h, m);
        }

        return String.format(Locale.getDefault(),
                "%d мин", m);
    }
}
