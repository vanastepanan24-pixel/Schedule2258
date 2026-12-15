package ru.schedule2258;

import android.app.Activity;
import android.app.AlertDialog;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

public class MainActivity extends Activity {

private SharedPreferences prefs;
private LinearLayout page;
private ScrollView scroll;

private final String[] widgetKeys = {
    "titleColor", "dayColor", "subjectColor",
    "roomColor", "timeColor", "countdownColor", "nextColor",
    "progressColor"
};

private final String[] widgetLabels = {
    "Заголовок виджета", "Названия дней", "Предметы",
    "Кабинеты", "Время пар", "Обратный отсчёт",
    "Группа 2258", "Круг прогресса"
};

private final int[] widgetDefaults = {
    Color.WHITE,
    Color.rgb(255,77,141),
    Color.WHITE,
    Color.rgb(70,145,255),
    Color.rgb(68,190,125),
    Color.LTGRAY,
    Color.LTGRAY,
    Color.rgb(80,180,255)
};

private final String[] appKeys = {
    "appBackground", "appCard", "appText",
    "appDay", "appSubject", "appTime",
    "appRoom", "appAccent"
};

private final String[] appLabels = {
    "Фон приложения", "Фон карточек", "Основной текст",
    "Названия дней", "Названия предметов",
    "Время занятий", "Кабинеты", "Акцентный цвет"
};

private final int[] appDefaults = {
    Color.rgb(10,10,10),
    Color.rgb(22,22,25),
    Color.WHITE,
    Color.rgb(160,115,255),
    Color.rgb(205,205,210),
    Color.rgb(255,160,55),
    Color.rgb(45,210,100),
    Color.rgb(150,100,255)
};

private final String[] days = {
    "ПОНЕДЕЛЬНИК", "ВТОРНИК", "СРЕДА",
    "ЧЕТВЕРГ", "ПЯТНИЦА", "СУББОТА"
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

    NotificationReceiver.createChannel(this);
    ScheduleNotifications.schedule(this);

    showScreen();
}

private int appColor(int index) {
    return prefs.getInt(appKeys[index], appDefaults[index]);
}

private int widgetColor(int index) {
    return prefs.getInt(widgetKeys[index], widgetDefaults[index]);
}

private GradientDrawable background(int color, int radius) {
    GradientDrawable drawable = new GradientDrawable();
    drawable.setColor(color);
    drawable.setCornerRadius(radius);
    drawable.setStroke(2, Color.rgb(35,35,39));
    return drawable;
}

private TextView text(String value, int size, int color, boolean bold) {
    TextView view = new TextView(this);
    view.setText(value);
    view.setTextSize(size);
    view.setTextColor(color);
    if (bold) view.setTypeface(null, Typeface.BOLD);
    return view;
}

private LinearLayout vertical() {
    LinearLayout layout = new LinearLayout(this);
    layout.setOrientation(LinearLayout.VERTICAL);
    return layout;
}

private void showScreen() {
    page = vertical();
    page.setPadding(18,18,18,18);
    page.setBackgroundColor(appColor(0));

    scroll = new ScrollView(this);
    scroll.setFillViewport(true);
    scroll.addView(page);

    TextView title = text(
        "РАСПИСАНИЕ НЕДЕЛИ " +
        (ScheduleData.isWeekB() ? "Б" : "А"),
        25, appColor(2), true
    );
    title.setPadding(4,12,4,22);
    page.addView(title);

    LinearLayout content = new LinearLayout(this);
    content.setOrientation(LinearLayout.HORIZONTAL);

    LinearLayout scheduleColumn = vertical();
    LinearLayout menuColumn = vertical();

    content.addView(scheduleColumn,
        new LinearLayout.LayoutParams(0,
            LinearLayout.LayoutParams.WRAP_CONTENT, 1.5f));

    LinearLayout.LayoutParams menuParams =
        new LinearLayout.LayoutParams(0,
            LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
    menuParams.leftMargin = 14;
    content.addView(menuColumn, menuParams);

    for (int d = 0; d < days.length; d++) {
        addDayCard(scheduleColumn, d);
    }

    addMenu(menuColumn);

    page.addView(content);

    setContentView(scroll);
}

private void addDayCard(LinearLayout parent, int day) {
    LinearLayout card = vertical();
    card.setPadding(15,13,15,15);
    card.setBackground(background(appColor(1), 28));

    LinearLayout.LayoutParams cardParams =
        new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        );
    cardParams.bottomMargin = 13;
    parent.addView(card, cardParams);

    TextView heading = text(
        "▣  " + days[day],
        19, appColor(3), true
    );
    heading.setPadding(0,0,0,10);
    card.addView(heading);

    int count = 0;

    for (int lesson = 0; lesson < 6; lesson++) {
        String subjectText =
            ScheduleData.getSubject(day, lesson);

        if (subjectText == null || subjectText.isEmpty()) continue;

        count++;

        TextView subject = text(
            (lesson + 1) + ". " + subjectText,
            17, appColor(4), true
        );
        subject.setPadding(0,5,0,2);
        card.addView(subject);

        LinearLayout details = new LinearLayout(this);
        details.setOrientation(LinearLayout.HORIZONTAL);

        TextView time = text(
            "◷ " + times[day][lesson],
            14, appColor(5), true
        );

        TextView room = text(
            "  ▫ " + ScheduleData.getRoom(day, lesson),
            14, appColor(6), true
        );

        details.addView(time,
            new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        details.addView(room,
            new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        card.addView(details);
    }

    if (count == 0) {
        card.addView(text("Занятий нет", 15,
            appColor(2), false));
    }
}

private void addMenu(LinearLayout menu) {
    addMenuTile(menu, "▦", "Расписание",
        appColor(7), () -> scroll.smoothScrollTo(0,0));

    addMenuTile(menu, "▥", "Статистика",
        Color.rgb(255,70,130), this::showStatistics);

    addMenuTile(menu, "⚙", "Настройки",
        Color.rgb(255,185,40), this::showSettings);

    addMenuTile(menu, "ⓘ", "О приложении",
        Color.rgb(40,175,230), this::showAbout);
}

private void addMenuTile(
    LinearLayout menu,
    String icon,
    String label,
    int color,
    Runnable action
) {
    LinearLayout tile = vertical();
    tile.setGravity(Gravity.CENTER);
    tile.setPadding(8,24,8,24);
    tile.setBackground(background(appColor(1), 28));

    LinearLayout.LayoutParams params =
        new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 145
        );
    params.bottomMargin = 13;
    menu.addView(tile, params);

    TextView iconView = text(icon, 43, color, true);
    iconView.setGravity(Gravity.CENTER);
    tile.addView(iconView);

    TextView labelView = text(label, 17, appColor(2), true);
    labelView.setGravity(Gravity.CENTER);
    labelView.setPadding(0,10,0,0);
    tile.addView(labelView);

    tile.setOnClickListener(v -> action.run());
}

private void showSettings() {
    LinearLayout settings = vertical();
    settings.setPadding(18,10,18,10);
    settings.setBackgroundColor(appColor(0));

    ScrollView settingsScroll = new ScrollView(this);
    settingsScroll.addView(settings);

    TextView heading = text(
        "ОБЩИЕ НАСТРОЙКИ",
        23, appColor(2), true
    );
    heading.setPadding(0,10,0,18);
    settings.addView(heading);

    addHeading(settings, "ЦВЕТА ПРИЛОЖЕНИЯ");

    for (int i = 0; i < appKeys.length; i++) {
        addColorButton(settings, appLabels[i],
            appKeys[i], appColor(i));
    }

    addHeading(settings, "ЦВЕТА ВИДЖЕТА");

    for (int i = 0; i < widgetKeys.length; i++) {
        addColorButton(settings, widgetLabels[i],
            widgetKeys[i], widgetColor(i));
    }

    Button back = new Button(this);
    back.setText("НАЗАД");
    back.setOnClickListener(v -> showScreen());
    settings.addView(back);

    setContentView(settingsScroll);
}

private void addHeading(LinearLayout parent, String value) {
    TextView heading = text(value, 18, appColor(3), true);
    heading.setPadding(0,18,0,8);
    parent.addView(heading);
}

private void addColorButton(
    LinearLayout parent,
    String label,
    String key,
    int currentColor
) {
    Button button = new Button(this);
    button.setText(label + " — выбрать цвет");
    button.setTextColor(Color.WHITE);
    button.setBackgroundTintList(
        ColorStateList.valueOf(currentColor)
    );

    button.setOnClickListener(v ->
        showColorDialog(label, key, currentColor)
    );

    parent.addView(button);
}

private void showColorDialog(
    String title,
    String key,
    int currentColor
) {
    String[] names = {
        "Белый", "Чёрный", "Красный", "Розовый",
        "Синий", "Голубой", "Зелёный", "Жёлтый",
        "Оранжевый", "Фиолетовый", "Серый",
        "Тёмно-серый"
    };

    int[] values = {
        Color.WHITE,
        Color.BLACK,
        Color.RED,
        Color.rgb(255,77,141),
        Color.BLUE,
        Color.CYAN,
        Color.GREEN,
        Color.YELLOW,
        Color.rgb(255,170,55),
        Color.rgb(180,110,255),
        Color.GRAY,
        Color.rgb(35,35,39)
    };

    int selected = -1;
    for (int i = 0; i < values.length; i++) {
        if (values[i] == currentColor) {
            selected = i;
            break;
        }
    }

    AlertDialog.Builder builder =
        new AlertDialog.Builder(this);

    builder.setTitle(title);

    builder.setSingleChoiceItems(names, selected,
        (dialog, which) -> {
            prefs.edit().putInt(key, values[which]).apply();
            dialog.dismiss();
            updateWidgets();
            showSettings();
        });

    builder.setNegativeButton("Отмена", null);
    builder.show();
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

private void showStatistics() {
    int total = 0;

    for (int d = 0; d < 6; d++) {
        for (int lesson = 0; lesson < 6; lesson++) {
            String subject =
                ScheduleData.getSubject(d, lesson);

            if (subject != null && !subject.isEmpty()) {
                total++;
            }
        }
    }

    new AlertDialog.Builder(this)
        .setTitle("СТАТИСТИКА")
        .setMessage(
            "Неделя " +
            (ScheduleData.isWeekB() ? "Б" : "А") +
            "\n\nВсего занятий: " + total +
            "\nУчебных дней: 6"
        )
        .setPositiveButton("Понятно", null)
        .show();
}

private void showAbout() {
    new AlertDialog.Builder(this)
        .setTitle("О ПРИЛОЖЕНИИ")
        .setMessage(
            "Расписание группы 2258\n\n" +
            "Автоматическое чередование недель А и Б.\n" +
            "Уведомления о начале занятий.\n" +
            "Виджет расписания."
        )
        .setPositiveButton("Закрыть", null)
        .show();
}

}
