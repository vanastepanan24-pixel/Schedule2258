package ru.schedule2258;

import android.app.Activity;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

public class MainActivity extends Activity {

    private SharedPreferences prefs;

    private final String[] keys = {
        "titleColor", "dayColor", "subjectColor",
        "roomColor", "timeColor", "countdownColor", "nextColor"
    };

    private final String[] labels = {
        "Заголовок", "Названия дней", "Предметы",
        "Кабинеты", "Время пар", "Текст до начала/конца",
        "Группа 2258"
    };

    private final int[] defaults = {
        Color.WHITE,
        Color.rgb(255,77,141),
        Color.WHITE,
        Color.rgb(70,145,255),
        Color.rgb(68,190,125),
        Color.LTGRAY,
        Color.LTGRAY
    };

    private final String[][] schedule = {
        {"ПОНЕДЕЛЬНИК",
         "4. История", "221", "5. Математика", "308", "6. Биология", "101"},
        {"ВТОРНИК",
         "4. Литература", "305", "5. Физика", "221", "6. Химия", "307"},
        {"СРЕДА",
         "4. Химия", "307", "5. ОБиЗР", "101", "6. Иностранный язык", "202"},
        {"ЧЕТВЕРГ",
         "4. Математика", "301", "5. Обществознание", "306"},
        {"ПЯТНИЦА",
         "1. Информатика", "212", "2. География", "104", "3. Русский язык", "305"},
        {"СУББОТА",
         "1. Литература", "221", "2. Физ-ра", "спортзал",
         "3. История", "221", "4. Физика", "101", "5. Математика", "309"}
    };

    private final String[][] times = {
        {"08:00–09:20","09:35–10:55","11:10–12:30","13:40–15:00","15:15–16:35","16:50–18:10"},
        {"08:00–09:20","09:35–10:55","11:10–12:30","13:40–15:00","15:15–16:35","16:50–18:10"},
        {"08:00–09:30","09:45–11:15","11:30–13:00","13:15–14:45","15:00–16:30","16:40–18:10"},
        {"08:00–09:30","09:45–11:15","11:30–13:00","13:15–14:45","15:00–16:30","16:40–18:10"},
        {"08:00–09:30","09:45–11:15","11:30–13:00","13:15–14:45","15:00–16:30","16:40–18:10"},
        {"08:00–09:20","09:30–10:50","11:00–12:20","12:30–13:50","14:00–15:20","15:30–16:50"}
    };

    @Override
    public void onCreate(Bundle state) {
        super.onCreate(state);
        prefs = getSharedPreferences("widget", MODE_PRIVATE);
        showScreen();
    }

    private void showScreen() {
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(20,20,20,20);
        page.setBackgroundColor(Color.rgb(18,18,18));

        ScrollView scroll = new ScrollView(this);
        scroll.addView(page);

        TextView title = new TextView(this);
        title.setText("РАСПИСАНИЕ ГРУППЫ 2258");
        title.setTextColor(getColorFor(0));
        title.setTextSize(25);
        title.setTypeface(null, Typeface.BOLD);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0,10,0,25);
        page.addView(title);

        addHeading(page, "НАСТРОЙКА ЦВЕТОВ");

        for (int i = 0; i < keys.length; i++) {
            addColorButton(page, i);
        }

        addHeading(page, "РАСПИСАНИЕ НЕДЕЛИ");

        for (int d = 0; d < schedule.length; d++) {
            String[] day = schedule[d];

            TextView dayView = new TextView(this);
            dayView.setText("\n" + day[0]);
            dayView.setTextColor(getColorFor(1));
            dayView.setTextSize(21);
            dayView.setTypeface(null, Typeface.BOLD);
            page.addView(dayView);

            for (int i = 1; i < day.length; i += 2) {
                int lessonNumber = (i - 1) / 2;

                TextView subject = new TextView(this);
                subject.setText(day[i]);
                subject.setTextColor(getColorFor(2));
                subject.setTextSize(17);
                subject.setPadding(0,8,0,0);
                page.addView(subject);

                TextView time = new TextView(this);
                time.setText("Время: " + times[d][lessonNumber]);
                time.setTextColor(getColorFor(4));
                time.setTextSize(14);
                page.addView(time);

                TextView room = new TextView(this);
                room.setText("Кабинет: " + day[i + 1]);
                room.setTextColor(getColorFor(3));
                room.setTextSize(15);
                page.addView(room);
            }
        }

        TextView weekend = new TextView(this);
        weekend.setText("\nВОСКРЕСЕНЬЕ — ВЫХОДНОЙ");
        weekend.setTextColor(getColorFor(1));
        weekend.setTextSize(20);
        weekend.setTypeface(null, Typeface.BOLD);
        page.addView(weekend);

        setContentView(scroll);
    }

    private void addHeading(LinearLayout page, String text) {
        TextView heading = new TextView(this);
        heading.setText("\n" + text);
        heading.setTextColor(Color.WHITE);
        heading.setTextSize(19);
        heading.setTypeface(null, Typeface.BOLD);
        page.addView(heading);
    }

    private void addColorButton(LinearLayout page, int index) {
        Button button = new Button(this);
        button.setText(labels[index] + " — выбрать цвет");
        button.setTextColor(Color.WHITE);
        button.setBackgroundTintList(
            android.content.res.ColorStateList.valueOf(getColorFor(index))
        );

        button.setOnClickListener(v -> {
            android.app.AlertDialog.Builder builder =
                new android.app.AlertDialog.Builder(this);

            String[] colors = {
                "Белый", "Чёрный", "Красный", "Розовый",
                "Синий", "Голубой", "Зелёный", "Жёлтый",
                "Оранжевый", "Фиолетовый", "Серый"
            };

            int[] values = {
                Color.WHITE, Color.BLACK, Color.RED,
                Color.rgb(255,77,141), Color.BLUE,
                Color.CYAN, Color.GREEN, Color.YELLOW,
                Color.rgb(255,170,55),
                Color.rgb(180,110,255), Color.GRAY
            };

            builder.setTitle(labels[index]);
            builder.setSingleChoiceItems(colors, -1, (dialog, which) -> {
                prefs.edit().putInt(keys[index], values[which]).apply();
                dialog.dismiss();
                updateWidgets();
                showScreen();
            });

            builder.setNegativeButton("Отмена", null);
            builder.show();
        });

        page.addView(button);
    }

    private int getColorFor(int index) {
        if (index == 5 || index == 6) {
            return prefs.getInt(
                keys[index],
                prefs.getInt("extraColor", defaults[index])
            );
        }

        return prefs.getInt(keys[index], defaults[index]);
    }

    private void updateWidgets() {
        AppWidgetManager manager = AppWidgetManager.getInstance(this);
        int[] ids = manager.getAppWidgetIds(
            new ComponentName(this, ScheduleWidget.class)
        );

        for (int id : ids) {
            ScheduleWidget.updateOne(this, manager, id);
        }
    }
}
