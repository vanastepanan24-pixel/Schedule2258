package ru.schedule2258;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.widget.RemoteViews;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class ScheduleWidget extends AppWidgetProvider {
    static class Lesson {
        String name, room, start, end;
        Lesson(String n, String r, String s, String e) { name=n; room=r; start=s; end=e; }
    }

    private static final Lesson[][] WEEK = new Lesson[][] {
        { null,null,null, new Lesson("История","221","13:40","15:00"), new Lesson("Математика","308","15:15","16:35"), new Lesson("Биология","101","16:50","18:10") },
        { null,null,null, new Lesson("Литература","305","13:40","15:00"), new Lesson("Физика","221","15:15","16:35"), new Lesson("Химия","307","16:50","18:10") },
        { null,null,null, new Lesson("Химия","307","13:15","14:45"), new Lesson("ОБиЗР","101","15:00","16:30"), new Lesson("Иностранный язык","202","16:40","18:10") },
        { null,null,null, new Lesson("Математика","301","13:15","14:45"), new Lesson("Обществознание","306","15:00","16:30"), null },
        { new Lesson("Информатика","212","08:00","09:30"), new Lesson("География","104","09:45","11:15"), new Lesson("Русский язык","305","11:30","13:00"), null,null,null },
        { new Lesson("Литература","221","08:00","09:20"), new Lesson("Физ-ра","спортзал","09:30","10:50"), new Lesson("История","221","11:00","12:20"), new Lesson("Физика","101","12:30","13:50"), new Lesson("Математика","309","14:00","15:20"), null }
    };

    private static final String[][] TIMES = {
        {"08:00","09:20","09:35","10:55","11:10","12:30","13:40","15:00","15:15","16:35","16:50","18:10"},
        {"08:00","09:20","09:35","10:55","11:10","12:30","13:40","15:00","15:15","16:35","16:50","18:10"},
        {"08:00","09:30","09:45","11:15","11:30","13:00","13:15","14:45","15:00","16:30","16:40","18:10"},
        {"08:00","09:30","09:45","11:15","11:30","13:00","13:15","14:45","15:00","16:30","16:40","18:10"},
        {"08:00","09:30","09:45","11:15","11:30","13:00","13:15","14:45","15:00","16:30","16:40","18:10"},
        {"08:00","09:20","09:30","10:50","11:00","12:20","12:30","13:50","14:00","15:20","15:30","16:50"}
    };
    private static final String[] DAYS = {"Понедельник","Вторник","Среда","Четверг","Пятница","Суббота","Воскресенье"};

    @Override public void onUpdate(Context c, AppWidgetManager m, int[] ids) {
        for (int id : ids) updateOne(c, m, id);
    }

    static void updateOne(Context c, AppWidgetManager manager, int id) {
        RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.widget_schedule);
        Calendar now = Calendar.getInstance();
        int dow = now.get(Calendar.DAY_OF_WEEK);
        int day = dow == Calendar.SUNDAY ? 6 : dow - Calendar.MONDAY;
        String dayName = DAYS[day];
        v.setTextViewText(R.id.widgetDay, "ГРУППА 2258 • " + dayName.toUpperCase(Locale.ROOT));

        SharedPreferences prefs = c.getSharedPreferences("widget", Context.MODE_PRIVATE);
        int[] colors = {Color.rgb(255,77,141), Color.rgb(70,145,255), Color.rgb(68,190,125), Color.rgb(180,110,255), Color.rgb(255,170,55), Color.WHITE};
        int accent = colors[Math.max(0, Math.min(colors.length-1, prefs.getInt("accent",0)))];
        v.setTextColor(R.id.widgetNext, accent);

        if (day == 6) {
            v.setTextViewText(R.id.widgetSubject, "Сегодня выходной");
            v.setTextViewText(R.id.widgetDetails, "Отдыхай! Новая неделя начнётся в понедельник.");
            v.setTextViewText(R.id.widgetNext, "Группа 2258");
        } else {
            int minutes = now.get(Calendar.HOUR_OF_DAY)*60 + now.get(Calendar.MINUTE);
            int current = -1, next = -1;
            for (int i=0; i<6; i++) {
                int s = toMinutes(TIMES[day][i*2]), e = toMinutes(TIMES[day][i*2+1]);
                if (minutes >= s && minutes < e) current = i;
                if (minutes < s && next == -1) next = i;
            }
            if (current >= 0) {
                Lesson lesson = WEEK[day][current];
                v.setTextViewText(R.id.widgetSubject, lesson == null ? "Окно • " + (current+1) + "-я пара" : lesson.name);
                v.setTextViewText(R.id.widgetDetails, (current+1) + "-я пара  •  " + TIMES[day][current*2] + "–" + TIMES[day][current*2+1] + (lesson == null ? "" : "  •  каб. " + lesson.room));
                if (current < 5) {
                    Lesson n = WEEK[day][current+1];
                    v.setTextViewText(R.id.widgetNext, "Далее: " + (n == null ? "окно" : n.name) + (n == null ? "" : " • каб. " + n.room));
                } else v.setTextViewText(R.id.widgetNext, "Это последняя пара на сегодня");
            } else if (next >= 0) {
                Lesson lesson = WEEK[day][next];
                v.setTextViewText(R.id.widgetSubject, "До пары: " + (lesson == null ? (next+1) + "-я пара" : lesson.name));
                v.setTextViewText(R.id.widgetDetails, (next+1) + "-я пара начнётся в " + TIMES[day][next*2] + (lesson == null ? "" : "  •  каб. " + lesson.room));
                v.setTextViewText(R.id.widgetNext, "Группа 2258 • расписание на сегодня");
            } else {
                v.setTextViewText(R.id.widgetSubject, "Занятия закончились");
                v.setTextViewText(R.id.widgetDetails, "На сегодня пар больше нет.");
                v.setTextViewText(R.id.widgetNext, "До завтра!");
            }
        }

        Intent intent = new Intent(c, MainActivity.class);
        PendingIntent pi = PendingIntent.getActivity(c, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        v.setOnClickPendingIntent(R.id.widgetRoot, pi);
        manager.updateAppWidget(id, v);
    }

    private static int toMinutes(String time) {
        String[] p = time.split(":");
        return Integer.parseInt(p[0])*60 + Integer.parseInt(p[1]);
    }
}
