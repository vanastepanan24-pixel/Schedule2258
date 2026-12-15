package ru.schedule2258;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.widget.RemoteViews;

import java.util.Calendar;

public class ScheduleWidget extends AppWidgetProvider {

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
    public void onUpdate(Context c, AppWidgetManager m, int[] ids) {
        for (int id : ids) updateOne(c, m, id);
    }

    static void updateOne(Context c, AppWidgetManager manager, int id) {
        RemoteViews v = new RemoteViews(
            c.getPackageName(), R.layout.widget_schedule
        );

        Calendar now = Calendar.getInstance();

        int dow = now.get(Calendar.DAY_OF_WEEK);
        int day = dow == Calendar.SUNDAY ? 6 : dow - Calendar.MONDAY;

        int minutes = now.get(Calendar.HOUR_OF_DAY) * 60
                    + now.get(Calendar.MINUTE);

        v.setTextViewText(
            R.id.widgetDay,
            "ГРУППА 2258 • " + DAYS[day]
        );

        SharedPreferences prefs =
            c.getSharedPreferences("widget", Context.MODE_PRIVATE);

        int[] colors = {
            Color.rgb(255,77,141), Color.rgb(70,145,255),
            Color.rgb(68,190,125), Color.rgb(180,110,255),
            Color.rgb(255,170,55), Color.WHITE
        };

        int accent = colors[Math.max(0, Math.min(5,
            prefs.getInt("accent", 0)))];

        v.setTextColor(R.id.widgetNext, accent);

        int current = -1;

        if (day < 6) {
            for (int i = 0; i < 6; i++) {
                if (WEEK[day][i] == null) continue;

                int start = toMinutes(TIMES[day][i * 2]);
                int end = toMinutes(TIMES[day][i * 2 + 1]);

                if (minutes >= start && minutes < end) {
                    current = i;
                    break;
                }
            }
        }

        int nextDay = -1;
        int nextLesson = -1;
        int bestDifference = Integer.MAX_VALUE;

        for (int offset = 0; offset < 7; offset++) {
            int checkDay = (day + offset) % 7;

            if (checkDay == 6) continue;

            for (int i = 0; i < 6; i++) {
                if (WEEK[checkDay][i] == null) continue;

                int start = toMinutes(TIMES[checkDay][i * 2]);
                int difference = offset * 1440 + start - minutes;

                if (difference > 0 && difference < bestDifference) {
                    bestDifference = difference;
                    nextDay = checkDay;
                    nextLesson = i;
                }
            }
        }

        if (current >= 0) {
            Lesson lesson = WEEK[day][current];

            v.setTextViewText(
                R.id.widgetSubject,
                "Сейчас: " + lesson.name
            );

            v.setTextViewText(
                R.id.widgetDetails,
                (current + 1) + "-я пара • " +
                TIMES[day][current * 2] + "–" +
                TIMES[day][current * 2 + 1] +
                " • каб. " + lesson.room
            );

        } else {
            v.setTextViewText(
                R.id.widgetSubject,
                "Сейчас занятий нет"
            );

            v.setTextViewText(
                R.id.widgetDetails,
                "Ожидаем следующую пару"
            );
        }

        if (nextLesson >= 0) {
            Lesson next = WEEK[nextDay][nextLesson];

            String dayText = nextDay == day
                ? "сегодня"
                : DAYS[nextDay].toLowerCase();

            int hours = bestDifference / 60;
            int mins = bestDifference % 60;

            String countdown;

            if (hours > 0) {
                countdown = hours + " ч " + mins + " мин";
            } else {
                countdown = mins + " мин";
            }

            v.setTextViewText(
                R.id.widgetNext,
                "Следующая: " + (nextLesson + 1) + "-я пара — " +
                next.name + "\n" +
                "Начало: " + TIMES[nextDay][nextLesson * 2] +
                " (" + dayText + ")" +
                "\nЧерез: " + countdown
            );

        } else {
            v.setTextViewText(
                R.id.widgetNext,
                "Занятий больше нет"
            );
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

    private static int toMinutes(String time) {
        String[] p = time.split(":");
        return Integer.parseInt(p[0]) * 60
             + Integer.parseInt(p[1]);
    }
}
