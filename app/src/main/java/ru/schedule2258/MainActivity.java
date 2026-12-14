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
import android.widget.ScrollView;
import android.widget.TextView;

public class MainActivity extends Activity {

    private final int[] accents = {
        Color.rgb(255,77,141),
        Color.rgb(70,145,255),
        Color.rgb(68,190,125),
        Color.rgb(180,110,255),
        Color.rgb(255,170,55),
        Color.WHITE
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
        page.setPadding(24, 24, 24, 24);
        page.setBackgroundColor(Color.rgb(18,18,18));

        ScrollView scroll = new ScrollView(this);
        scroll.addView(page);

        TextView title = new TextView(this);
        title.setText("РАСПИСАНИЕ ГРУППЫ 2258");
        title.setTextColor(Color.WHITE);
        title.setTextSize(25);
        title.setGravity(Gravity.CENTER);
        page.addView(title);

        TextView hint = new TextView(this);
        hint.setText("\nЦвет виджета:");
        hint.setTextColor(Color.LTGRAY);
        hint.setTextSize(17);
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
        schedule.setTextColor(Color.WHITE);
        schedule.setTextSize(17);
        schedule.setPadding(0, 24, 0, 24);

        schedule.setText(
            "\nПОНЕДЕЛЬНИК\n" +
            "4. История — каб. 221\n" +
            "5. Математика — каб. 308\n" +
            "6. Биология — каб. 101\n\n" +

            "ВТОРНИК\n" +
            "4. Литература — каб. 305\n" +
            "5. Физика — каб. 221\n" +
            "6. Химия — каб. 307\n\n" +

            "СРЕДА\n" +
            "4. Химия — каб. 307\n" +
            "5. ОБиЗР — каб. 101\n" +
            "6. Иностранный язык — каб. 202\n\n" +

            "ЧЕТВЕРГ\n" +
            "4. Математика — каб. 301\n" +
            "5. Обществознание — каб. 306\n\n" +

            "ПЯТНИЦА\n" +
            "1. Информатика — каб. 212\n" +
            "2. География — каб. 104\n" +
            "3. Русский язык — каб. 305\n\n" +

            "СУББОТА\n" +
            "1. Литература — каб. 221\n" +
            "2. Физ-ра — спортзал\n" +
            "3. История — каб. 221\n" +
            "4. Физика — каб. 101\n" +
            "5. Математика — каб. 309\n\n" +

            "ВОСКРЕСЕНЬЕ — ВЫХОДНОЙ"
        );

        page.addView(schedule);
        setContentView(scroll);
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
