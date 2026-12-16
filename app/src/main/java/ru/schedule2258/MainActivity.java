package ru.schedule2258;

import android.app.Activity;
import android.appwidget.AppWidgetManager;
import android.app.AlertDialog;
import android.content.ComponentName;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.RadioButton;

public class MainActivity extends Activity {

private SharedPreferences prefs;
private ScrollView scroll;
private boolean settingsOpen = false;

private final String[] widgetKeys = {
"titleColor", "dayColor", "subjectColor",
"roomColor", "timeColor", "countdownColor",
"nextColor", "progressColor"
};

private final String[] widgetLabels = {
"Заголовок виджета", "Названия дней", "Предметы",
"Кабинеты", "Время пар", "Обратный отсчёт",
"Группа 2258", "Круг прогресса"
};

private final int[] widgetDefaults = {
Color.WHITE, Color.rgb(255,77,141), Color.WHITE,
Color.rgb(70,145,255), Color.rgb(68,190,125),
Color.LTGRAY, Color.LTGRAY, Color.rgb(80,180,255)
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
Color.rgb(10,10,10), Color.rgb(22,22,25),
Color.WHITE, Color.rgb(160,115,255),
Color.rgb(205,205,210), Color.rgb(255,160,55),
Color.rgb(45,210,100), Color.rgb(150,100,255)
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

if (bold) {
    view.setTypeface(null, Typeface.BOLD);
}

return view;

}

private LinearLayout vertical() {
LinearLayout layout = new LinearLayout(this);
layout.setOrientation(LinearLayout.VERTICAL);
return layout;
}

private int dp(int value) {
return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
}

private void showScreen() {
settingsOpen = false;

LinearLayout page = vertical();
page.setPadding(dp(12), dp(12), dp(12), dp(18));
page.setBackgroundColor(appColor(0));

scroll = new ScrollView(this);
scroll.setFillViewport(true);
scroll.addView(page);

LinearLayout emblem = vertical();
emblem.setGravity(Gravity.CENTER);
emblem.setPadding(dp(12), dp(14), dp(12), dp(14));
emblem.setBackground(background(appColor(1), dp(22)));

LinearLayout.LayoutParams emblemParams =
    new LinearLayout.LayoutParams(
        LinearLayout.LayoutParams.MATCH_PARENT,
        LinearLayout.LayoutParams.WRAP_CONTENT
    );

emblemParams.bottomMargin = dp(14);
page.addView(emblem, emblemParams);

TextView emblemIcon = text("◷", 38, appColor(7), true);
emblemIcon.setGravity(Gravity.CENTER);
emblem.addView(emblemIcon);

TextView emblemTitle = text("2258", 30, appColor(3), true);
emblemTitle.setGravity(Gravity.CENTER);
emblem.addView(emblemTitle);

TextView emblemSubtitle = text(
    "РАСПИСАНИЕ ГРУППЫ",
    13, appColor(2), true
);
emblemSubtitle.setGravity(Gravity.CENTER);
emblem.addView(emblemSubtitle);

TextView title = text(
    "РАСПИСАНИЕ НЕДЕЛИ " +
    (ScheduleData.isWeekB() ? "Б" : "А"),
    24, appColor(2), true
);

title.setPadding(dp(4), dp(8), dp(4), dp(14));
page.addView(title);

LinearLayout daysColumn = vertical();

for (int d = 0; d < 6; d++) {
    addDayCard(daysColumn, d);
}

page.addView(daysColumn);

TextView menuHeading = text(
    "ДОПОЛНИТЕЛЬНО", 19, appColor(2), true
);

menuHeading.setPadding(dp(4), dp(18), dp(4), dp(12));
page.addView(menuHeading);

addMenu(page);

setContentView(scroll);

}

private void addDayCard(LinearLayout parent, int day) {
LinearLayout card = vertical();
card.setPadding(dp(12), dp(14), dp(12), dp(14));
card.setBackground(background(appColor(1), dp(22)));

LinearLayout.LayoutParams params =
    new LinearLayout.LayoutParams(
        LinearLayout.LayoutParams.MATCH_PARENT,
        LinearLayout.LayoutParams.WRAP_CONTENT
    );

params.bottomMargin = dp(10);
parent.addView(card, params);

TextView heading = text(
    days[day], 18, appColor(3), true
);

heading.setGravity(Gravity.CENTER);
heading.setPadding(0, 0, 0, dp(12));
card.addView(heading);

LinearLayout header = new LinearLayout(this);
header.setOrientation(LinearLayout.HORIZONTAL);
header.setGravity(Gravity.CENTER_VERTICAL);
header.setPadding(0, 0, 0, dp(8));

addColumn(header, "ПРЕДМЕТ", 1.5f, appColor(7), 12);
addColumn(header, "ВРЕМЯ", 1.2f, appColor(7), 12);
addColumn(header, "КАБИНЕТ", 0.9f, appColor(7), 12);

card.addView(header);

int count = 0;

for (int lesson = 0; lesson < 6; lesson++) {
    String subjectText =
        ScheduleData.getSubject(day, lesson);

    if (subjectText == null || subjectText.isEmpty()) {
        continue;
    }

    count++;

    LinearLayout row = new LinearLayout(this);
    row.setOrientation(LinearLayout.HORIZONTAL);
    row.setGravity(Gravity.CENTER_VERTICAL);
    row.setPadding(0, dp(8), 0, dp(8));

    String roomText = ScheduleData.getRoom(day, lesson);

    addColumn(row, (lesson + 1) + ". " + subjectText,
        1.5f, appColor(4), 14);

    addColumn(row, times[day][lesson],
        1.2f, appColor(5), 13);

    addColumn(row, roomText,
        0.9f, appColor(6), 13);

    card.addView(row);
}

if (count == 0) {
    card.addView(text(
        "Занятий нет", 15, appColor(2), false
    ));
}

}

private void addColumn(
LinearLayout row,
String value,
float weight,
int color,
int size
) {
TextView view = text(value, size, color, true);
view.setSingleLine(true);
view.setEllipsize(TextUtils.TruncateAt.END);

row.addView(view,
    new LinearLayout.LayoutParams(
        0,
        LinearLayout.LayoutParams.WRAP_CONTENT,
        weight
    )
);

}

private void addMenu(LinearLayout parent) {
Button settingsButton = new Button(this);
settingsButton.setText("⚙  НАСТРОЙКИ");
settingsButton.setTextSize(17);
settingsButton.setTextColor(Color.WHITE);
settingsButton.setBackgroundTintList(
ColorStateList.valueOf(Color.rgb(255,185,40))
);

LinearLayout.LayoutParams params =
    new LinearLayout.LayoutParams(
        LinearLayout.LayoutParams.MATCH_PARENT,
        dp(60)
    );

params.setMargins(dp(4), dp(4), dp(4), dp(8));
parent.addView(settingsButton, params);

settingsButton.setOnClickListener(v -> showSettings());

}

private void showSettings() {
settingsOpen = true;

LinearLayout settings = vertical();
settings.setPadding(dp(18), dp(10), dp(18), dp(16));
settings.setBackgroundColor(appColor(0));

ScrollView settingsScroll = new ScrollView(this);
settingsScroll.setFillViewport(true);
settingsScroll.addView(settings);

TextView heading = text(
    "НАСТРОЙКИ", 23, appColor(2), true
);

heading.setGravity(Gravity.CENTER);
heading.setPadding(0, dp(10), 0, dp(18));
settings.addView(heading);

addHeading(settings, "ДОПОЛНИТЕЛЬНО");

Button statisticsButton = new Button(this);
statisticsButton.setText("СТАТИСТИКА");
statisticsButton.setTextSize(16);
statisticsButton.setOnClickListener(v -> showStatistics());
settings.addView(statisticsButton, fullWidthParams());

Button aboutButton = new Button(this);
aboutButton.setText("О ПРИЛОЖЕНИИ");
aboutButton.setTextSize(16);
aboutButton.setOnClickListener(v -> showAbout());
settings.addView(aboutButton, fullWidthParams());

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
settings.addView(back, fullWidthParams());

setContentView(settingsScroll);

}

private LinearLayout.LayoutParams fullWidthParams() {
LinearLayout.LayoutParams params =
new LinearLayout.LayoutParams(
LinearLayout.LayoutParams.MATCH_PARENT,
LinearLayout.LayoutParams.WRAP_CONTENT
);

params.bottomMargin = dp(6);
return params;

}

private void addHeading(LinearLayout parent, String value) {
TextView heading = text(value, 18, appColor(3), true);
heading.setPadding(0, dp(18), 0, dp(8));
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

parent.addView(button, fullWidthParams());

}

private void showColorDialog(
String title,
String key,
int currentColor
) {
String[] names = {
"Белый",
"Чёрный",
"Нежно-розовый",
"Пудровый",
"Персиковый",
"Мягкий оранжевый",
"Лавандовый",
"Сиреневый",
"Нежно-голубой",
"Мятный",
"Шалфейный",
"Нежно-зелёный",
"Светло-бежевый",
"Песочный",
"Светло-серый",
"Графитовый",
"Тёмно-синий",
"Тёмно-фиолетовый"
};

int[] values = {
    Color.WHITE,
    Color.BLACK,
    Color.rgb(245,190,205),
    Color.rgb(225,180,190),
    Color.rgb(255,210,185),
    Color.rgb(245,190,145),
    Color.rgb(205,190,235),
    Color.rgb(185,165,220),
    Color.rgb(175,215,235),
    Color.rgb(175,220,205),
    Color.rgb(180,195,175),
    Color.rgb(195,225,185),
    Color.rgb(235,220,195),
    Color.rgb(215,195,165),
    Color.rgb(205,205,210),
    Color.rgb(65,70,80),
    Color.rgb(45,65,100),
    Color.rgb(75,55,100)
};

boolean isWidgetColor = false;

for (String widgetKey : widgetKeys) {
    if (widgetKey.equals(key)) {
        isWidgetColor = true;
        break;
    }
}

final boolean updateWidget = isWidgetColor;

AlertDialog.Builder builder =
    new AlertDialog.Builder(this);

builder.setTitle(title);

ScrollView colorScroll = new ScrollView(this);
LinearLayout colorList = vertical();

colorList.setPadding(dp(12), dp(4), dp(12), dp(4));
colorScroll.addView(colorList);

AlertDialog dialog = builder
    .setView(colorScroll)
    .setNegativeButton("Отмена", null)
    .create();

for (int i = 0; i < names.length; i++) {
    final int index = i;

    LinearLayout row = new LinearLayout(this);
    row.setOrientation(LinearLayout.HORIZONTAL);
    row.setGravity(Gravity.CENTER_VERTICAL);
    row.setPadding(dp(8), dp(7), dp(8), dp(7));

    RadioButton radio = new RadioButton(this);
    radio.setClickable(false);
    radio.setFocusable(false);
    radio.setChecked(values[i] == currentColor);

    row.addView(radio,
        new LinearLayout.LayoutParams(dp(42), dp(48))
    );

    TextView name = text(names[i], 17, Color.BLACK, true);

    row.addView(name,
        new LinearLayout.LayoutParams(
            0,
            LinearLayout.LayoutParams.WRAP_CONTENT,
            1
        )
    );

    if (i != 0 && i != 1) {
        View colorSample = new View(this);

        GradientDrawable sampleBackground =
            new GradientDrawable();

        sampleBackground.setColor(values[i]);
        sampleBackground.setCornerRadius(dp(7));
        sampleBackground.setStroke(
            dp(1),
            Color.rgb(130,130,130)
        );

        colorSample.setBackground(sampleBackground);

        LinearLayout.LayoutParams sampleParams =
            new LinearLayout.LayoutParams(dp(32), dp(32));

        sampleParams.leftMargin = dp(8);
        row.addView(colorSample, sampleParams);
    } else {
        View emptySpace = new View(this);

        row.addView(emptySpace,
            new LinearLayout.LayoutParams(dp(32), dp(32))
        );
    }

    row.setOnClickListener(v -> {
        prefs.edit().putInt(key, values[index]).apply();

        dialog.dismiss();

        if (updateWidget) {
            updateWidgets();
        }

        showSettings();
    });

    colorList.addView(row,
        new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
    );
}

dialog.show();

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

@Override
public void onBackPressed() {
if (settingsOpen) {
showScreen();
} else {
super.onBackPressed();
}
}

            }
