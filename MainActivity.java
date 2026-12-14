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
        Color.rgb(255, 77, 141), Color.rgb(70, 145, 255),
        Color.rgb(68, 190, 125), Color.rgb(180, 110, 255),
        Color.rgb(255, 170, 55), Color.WHITE
    };
    private final String[] names = {"Розовый", "Синий", "Зелёный", "Фиолетовый", "Оранжевый", "Белый"};

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        SharedPreferences prefs = getSharedPreferences("widget", MODE_PRIVATE);
        int selected = prefs.getInt("accent", 0);

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(24, 32, 24, 24);
        page.setBackgroundColor(Color.rgb(18,18,18));

        TextView title = new TextView(this);
        title.setText("Расписание 2258");
        title.setTextColor(Color.WHITE);
        title.setTextSize(26);
        title.setGravity(Gravity.CENTER_VERTICAL);
        page.addView(title);

        TextView hint = new TextView(this);
        hint.setText("Выбери цвет акцента виджета:");
        hint.setTextColor(Color.LTGRAY);
        hint.setTextSize(16);
        hint.setPadding(0, 24, 0, 12);
        page.addView(hint);

        for (int i = 0; i < accents.length; i++) {
            final int index = i;
            Button b = new Button(this);
            b.setText(names[i] + (i == selected ? "  ✓" : ""));
            b.setTextColor(Color.WHITE);
            b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(accents[i]));
            b.setOnClickListener(v -> {
                prefs.edit().putInt("accent", index).apply();
                updateWidgets();
                recreate();
            });
            page.addView(b, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        }

        TextView note = new TextView(this);
        note.setText("Добавь виджет на главный экран: удерживай пустое место рабочего стола → Виджеты → Расписание 2258.");
        note.setTextColor(Color.LTGRAY);
        note.setTextSize(14);
        note.setPadding(0, 24, 0, 0);
        page.addView(note);

        setContentView(page);
    }

    private void updateWidgets() {
        AppWidgetManager manager = AppWidgetManager.getInstance(this);
        int[] ids = manager.getAppWidgetIds(new ComponentName(this, ScheduleWidget.class));
        for (int id : ids) ScheduleWidget.updateOne(this, manager, id);
    }
}
