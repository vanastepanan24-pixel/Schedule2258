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

import java.time.DayOfWeek;
import java.time.LocalDate;

public class MainActivity extends Activity {

private SharedPreferences prefs;
private LinearLayout root;
private LinearLayout content;
private int currentTab = 0;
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
    Color.rgb(7,9,25), Color.rgb(18,23,55),
    Color.WHITE, Color.rgb(130,100,255),
    Color.rgb(220,225,255), Color.rgb(80,190,255),
    Color.rgb(100,190,255), Color.rgb(130,65,255)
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

    showMainLayout();
}

private int appColor(int index) {
    return prefs.getInt(appKeys[index], appDefaults[index]);
}

private int widgetColor(int index) {
    return prefs.getInt(widgetKeys[index], widgetDefaults[index]);
}

private int dp(int value) {
    return (int)(value * getResources().getDisplayMetrics().density + 0.5f);
}

private GradientDrawable background(int color, int radius, int strokeColor) {
    GradientDrawable drawable = new GradientDrawable();
    drawable.setColor(color);
    drawable.setCornerRadius(dp(radius));
    drawable.setStroke(dp(1), strokeColor);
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

private void showMainLayout() {
    settingsOpen = false;

    root = vertical();
    root.setBackgroundColor(appColor(0));

    content = vertical();

    ScrollView scroll = new ScrollView(this);
    scroll.setFillViewport(true);
    scroll.addView(content);

    root.addView(scroll, new LinearLayout.LayoutParams(
        LinearLayout.LayoutParams.MATCH_PARENT, 0, 1
    ));

    addBottomMenu();

    setContentView(root);
    showTab(currentTab);
}

private void showTab(int tab) {
    currentTab = tab;
    settingsOpen = tab == 2;
    content.removeAllViews();

    if (tab == 0) showHome();
    else if (tab == 1) showSchedule();
    else showSettings();

    updateBottomMenu();
}

private void showHome() {
    content.setPadding(dp(16), dp(18), dp(16), dp(20));

    LinearLayout emblem = vertical();
    emblem.setGravity(Gravity.CENTER);
    emblem.setPadding(dp(16), dp(25), dp(16), dp(25));
    emblem.setBackground(background(appColor(1), 26, appColor(7)));

    TextView icon = text("🎓", 48, Color.WHITE, true);
    icon.setGravity(Gravity.CENTER);
    emblem.addView(icon);

    TextView number = text("2258", 38, appColor(3), true);
    number.setGravity(Gravity.CENTER);
    emblem.addView(number);

    TextView subtitle = text("РАСПИСАНИЕ ГРУППЫ", 13, appColor(2), true);
    subtitle.setGravity(Gravity.CENTER);
    emblem.addView(subtitle);

    TextView motto = text(
        "Учиться. Развиваться. Побеждать.",
        14, appColor(2), false
    );
    motto.setGravity(Gravity.CENTER);
    motto.setPadding(0, dp(10), 0, 0);
    emblem.addView(motto);

    addCard(content, emblem);

    TextView title = text("СЕГОДНЯ", 22, appColor(2), true);
    title.setPadding(0, dp(20), 0, dp(10));
    content.addView(title);

    LocalDate today = LocalDate.now();
    int day = today.getDayOfWeek().getValue() - 1;

    TextView date = text(
        today.format(java.time.format.DateTimeFormatter.ofPattern("EEEE, d MMMM")),
        16, appColor(2), false
    );
    content.addView(date);

    if (day >= 0 && day < 6) {
        addTodayLessons(content, day);
    } else {
        addInfoCard(content, "Сегодня выходной", "Отдыхай и набирайся сил!");
    }

    Button scheduleButton = new Button(this);
    scheduleButton.setText("РАСПИСАНИЕ НА НЕДЕЛЮ  →");
    scheduleButton.setTextColor(Color.WHITE);
    scheduleButton.setBackgroundTintList(
        ColorStateList.valueOf(appColor(7))
    );
    scheduleButton.setOnClickListener(v -> showTab(1));

    LinearLayout.LayoutParams buttonParams =
        new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, dp(58)
        );
    buttonParams.topMargin = dp(18);
    content.addView(scheduleButton, buttonParams);
}

private void addTodayLessons(LinearLayout parent, int day) {
    boolean found = false;

    for (int lesson = 0; lesson < 6; lesson++) {
        String subject = ScheduleData.getSubject(day, lesson);

        if (subject == null || subject.isEmpty()) continue;

        if (!found) {
            TextView heading = text(
                "ЗАНЯТИЯ СЕГОДНЯ", 17, appColor(3), true
            );
            heading.setPadding(0, dp(18), 0, dp(10));
            parent.addView(heading);
            found = true;
        }

        String room = ScheduleData.getRoom(day, lesson);

        addInfoCard(
            parent,
            "Пара " + (lesson + 1) + " · " + subject,
            times[day][lesson] + "   Каб. " + room
        );
    }

    if (!found) {
        addInfoCard(parent, "Занятий сегодня нет", "Можно отдохнуть!");
    }
}

private void showSchedule() {
    content.setPadding(dp(14), dp(18), dp(14), dp(20));

    TextView title = text("Schedule2258", 27, appColor(2), true);
    title.setPadding(dp(4), dp(4), dp(4), dp(14));
    content.addView(title);

    addInfoCard(
        content,
        "НЕДЕЛЯ " + (ScheduleData.isWeekB() ? "Б" : "А"),
        "Расписание автоматически чередуется"
    );

    for (int d = 0; d < 6; d++) {
        addDayCard(content, d);
    }
}

private void addDayCard(LinearLayout parent, int day) {
    LinearLayout card = vertical();
    card.setPadding(dp(14), dp(14), dp(14), dp(14));
    card.setBackground(background(appColor(1), 20, appColor(7)));

    LinearLayout.LayoutParams params =
        new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        );
    params.bottomMargin = dp(12);
    parent.addView(card, params);

    TextView heading = text(days[day], 17, appColor(3), true);
    heading.setPadding(0, 0, 0, dp(12));
    card.addView(heading);

    int count = 0;

    for (int lesson = 0; lesson < 6; lesson++) {
        String subject = ScheduleData.getSubject(day, lesson);
        if (subject == null || subject.isEmpty()) continue;

        count++;

        String room = ScheduleData.getRoom(day, lesson);

        LinearLayout row = vertical();
        row.setPadding(dp(10), dp(9), dp(10), dp(9));
        row.setBackground(background(
            Color.rgb(12,16,42), 14, Color.rgb(40,50,100)
        ));

        LinearLayout.LayoutParams rowParams =
            new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            );
        rowParams.bottomMargin = dp(7);
        card.addView(row, rowParams);

        TextView subjectView = text(
            (lesson + 1) + ". " + subject,
            15, appColor(4), true
        );
        row.addView(subjectView);

        TextView details = text(
            times[day][lesson] + "     Каб. " + room,
            13, appColor(5), false
        );
        details.setPadding(0, dp(4), 0, 0);
        row.addView(details);
    }

    if (count == 0) {
        card.addView(text("Занятий нет", 14, appColor(2), false));
    }
}

private void addCard(LinearLayout parent, View view) {
    LinearLayout.LayoutParams params =
        new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        );
    params.bottomMargin = dp(12);
    parent.addView(view, params);
}

private void addInfoCard(LinearLayout parent, String title, String detail) {
    LinearLayout card = vertical();
    card.setPadding(dp(15), dp(15), dp(15), dp(15));
    card.setBackground(background(appColor(1), 20, appColor(7)));

    TextView titleView = text(title, 17, appColor(2), true);
    card.addView(titleView);

    TextView detailView = text(detail, 14, appColor(5), false);
    detailView.setPadding(0, dp(7), 0, 0);
    card.addView(detailView);

    addCard(parent, card);
}

private void addBottomMenu() {
    LinearLayout menu = new LinearLayout(this);
    menu.setOrientation(LinearLayout.HORIZONTAL);
    menu.setGravity(Gravity.CENTER);
    menu.setPadding(dp(5), dp(7), dp(5), dp(7));
    menu.setBackground(background(
        Color.rgb(12,14,35), 22, appColor(7)
    ));

    String[] labels = {"⌂\nГлавная", "▦\nРасписание", "⚙\nНастройки"};

    for (int i = 0; i < 3; i++) {
        final int tab = i;

        TextView button = text(
            labels[i], 14,
            currentTab == i ? appColor(7) : appColor(2),
            true
        );
        button.setGravity(Gravity.CENTER);
        button.setPadding(0, dp(7), 0, dp(7));
        button.setOnClickListener(v -> showTab(tab));

        menu.addView(button, new LinearLayout.LayoutParams(
            0, dp(58), 1
        ));
    }

    root.addView(menu, new LinearLayout.LayoutParams(
        LinearLayout.LayoutParams.MATCH_PARENT, dp(66)
    ));
}

private void updateBottomMenu() {
    if (root == null) return;

    if (root.getChildCount() > 1) {
        root.removeViewAt(1);
    }
    addBottomMenu();
}

private void showSettings() {
    content.setPadding(dp(16), dp(18), dp(16), dp(20));

    TextView heading = text("НАСТРОЙКИ", 25, appColor(2), true);
    heading.setGravity(Gravity.CENTER);
    heading.setPadding(0, dp(10), 0, dp(20));
    content.addView(heading);

    addHeading(content, "ОФОРМЛЕНИЕ");

    String[] themes = {"Светлая", "Тёмная", "Синяя", "Фиолетовая"};
    int[] themeColors = {
        Color.rgb(235,240,255),
        Color.rgb(7,9,25),
        Color.rgb(5,20,55),
        Color.rgb(25,8,50)
    };

    for (int i = 0; i < themes.length; i++) {
        final int index = i;
        Button themeButton = new Button(this);
        themeButton.setText(themes[i]);
        themeButton.setOnClickListener(v -> {
            prefs.edit().putInt("appBackground", themeColors[index]).apply();
            showTab(2);
        });
        content.addView(themeButton, fullWidthParams());
    }

    addHeading(content, "ЦВЕТА ПРИЛОЖЕНИЯ");

    for (int i = 0; i < appKeys.length; i++) {
        addColorButton(content, appLabels[i], appKeys[i], appColor(i));
    }

    addHeading(content, "ЦВЕТА ВИДЖЕТА");

    for (int i = 0; i < widgetKeys.length; i++) {
        addColorButton(content, widgetLabels[i], widgetKeys[i], widgetColor(i));
    }

    addHeading(content, "ДОПОЛНИТЕЛЬНО");

    Button about = new Button(this);
    about.setText("О ПРИЛОЖЕНИИ");
    about.setOnClickListener(v -> showAbout());
    content.addView(about, fullWidthParams());
}

private void addHeading(LinearLayout parent, String value) {
    TextView heading = text(value, 17, appColor(3), true);
    heading.setPadding(0, dp(18), 0, dp(10));
    parent.addView(heading);
}

private LinearLayout.LayoutParams fullWidthParams() {
    LinearLayout.LayoutParams params =
        new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        );
    params.bottomMargin = dp(7);
    return params;
}

private void addColorButton(
    LinearLayout parent, String label, String key, int color
) {
    Button button = new Button(this);
    button.setText(label + " — выбрать цвет");
    button.setTextColor(Color.WHITE);
    button.setBackgroundTintList(ColorStateList.valueOf(color));
    button.setOnClickListener(v -> showColorDialog(label, key, color));
    parent.addView(button, fullWidthParams());
}

private void showColorDialog(String title, String key, int currentColor) {
    String[] names = {
        "Белый","Чёрный","Красный","Розовый",
        "Синий","Голубой","Зелёный","Жёлтый",
        "Оранжевый","Фиолетовый","Серый","Тёмно-серый"
    };

    int[] values = {
        Color.WHITE, Color.BLACK, Color.RED,
        Color.rgb(255,77,141), Color.BLUE, Color.CYAN,
        Color.GREEN, Color.YELLOW, Color.rgb(255,170,55),
        Color.rgb(180,110,255), Color.GRAY, Color.rgb(35,35,39)
    };

    int selected = -1;
    for (int i = 0; i < values.length; i++) {
        if (values[i] == currentColor) {
            selected = i;
            break;
        }
    }

    new AlertDialog.Builder(this)
        .setTitle(title)
        .setSingleChoiceItems(names, selected, (dialog, which) -> {
            prefs.edit().putInt(key, values[which]).apply();
            dialog.dismiss();
            updateWidgets();
            showTab(2);
        })
        .setNegativeButton("Отмена", null)
        .show();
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
    if (currentTab != 0) {
        showTab(0);
    } else {
        super.onBackPressed();
    }
}

}
