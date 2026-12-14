package ru.schedule2258;

import android.app.Activity;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
    private final int[] accents = {
        Color.rgb(255,77,141), Color.rgb(70,145,255),
        Color.rgb(68,190,125), Color.rgb(180,110,255),
        Color.rgb(255,170,55), Color.WHITE
    };

    private final String[] names = {
        "Розовый", "Синий", "Зелёный",
        "Фиолетовый", "Оранжевый", "Белый"
    };

    @Override
    public void onCreate(Bundle state) {
        super.onCreate(state);

        SharedPreferences prefs =
            getSharedPreferences("widget", MODE_PRIVATE);

        int selected = prefs.getInt("accent", 0);

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(24, 32, 24, 24);
        page.setBackgroundColor(Color.rgb(18,18,18));

        TextView title = new TextView(this);
        title.setText("Расписание группы 2258");
        title.setTextColor(Color.WHITE);
        title.setTextSize(26);
        page.addView(title);

        TextView hint = new TextView(this);
        hint.setText("Выбери цвет виджета:");
        hint.setTextColor(Color.LTGRAY);
        hint.setTextSize(16);
        hint.setPadding(0, 24, 0, 12);
        page.addView(hint);

        for (int i = 0; i < accents.length; i++) {
            final int index = i;
            Button b = new Button(this);
            b.setText(names[i] + (i == selected ? " ✓" : ""));
            b.setTextColor(Color.WHITE);
            b.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(accents[i])
            );

            b.setOnClickListener(v -> {
                prefs.edit().putInt("accent", index).apply();
                updateWidgets();
                recreate();
            });

            page.addView(b);
        }

        TextView schedule = new TextView(this);
        schedule.setText(
            "\nПОЛНОЕ РАСПИСАНИЕ\n\n" +
            "Понедельник\n4. История — 221\n5. Математика — 308\n6. Биология — 101\n\n" +
            "Вторник\n4. Литература — 305\n5. Физика — 221\n6. Химия — 307\n\n" +
            "Среда\n4. Химия — 307\n5. ОБиЗР — 101\n6. Иностранный язык — 202\n\n" +
            "Четверг\n4. Математика — 301\n5. Обществознание — 306\n\n" +
            "Пятница\n1. Информатика — 212\n2. География — 104\n3. Русский язык — 305\n\n" +
            "Суббота\n1. Литература — 221\n2. Физ-ра — спортзал\n3. История — 221\n4. Физика — 101\n5. Математика — 309\n\n" +
            "Воскресенье — выходной"
        );
        schedule.setTextColor(Color.WHITE);
        schedule.setTextSize(16);
        schedule.setPadding(0, 28, 0, 20);
        page.addView(schedule);

        setContentView(page);
    }

    private void updateWidgets() {
        AppWidgetManager manager =
            AppWidgetManager.getInstance(this);

        int[] ids = manager.getAppWidgetIds(
            new ComponentName(this, ScheduleWidget.class)
        );

        for (int id : ids) {
            ScheduleWidget.updateOne(this, manager, id);
        }
    }
}
