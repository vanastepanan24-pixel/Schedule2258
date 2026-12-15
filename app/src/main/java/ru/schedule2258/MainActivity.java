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
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class MainActivity extends Activity {

private SharedPreferences prefs;
private LinearLayout root;
private LinearLayout content;
private LinearLayout bottomMenu;
private int currentTab = 0;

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
    Color.rgb(20,25,38),
    Color.rgb(34,42,58),
    Color.rgb(245,247,250),
    Color.rgb(160,190,235),
    Color.rgb(245,247,250),
    Color.rgb(150,205,235),
    Color.rgb(180,195,215),
    Color.rgb(110,150,205)
};

private final int[][] themePalettes = {
    {
        Color.rgb(242,245,249),
        Color.rgb(255,255,255),
        Color.rgb(35,45,60),
        Color.rgb(65,100,145),
        Color.rgb(45,55,70),
        Color.rgb(65,110,155),
        Color.rgb(90,105,125),
        Color.rgb(85,125,175)
    },
    {
        Color.rgb(20,25,38),
        Color.rgb(34,42,58),
        Color.rgb(245,247,250),
        Color.rgb(160,190,235),
        Color.rgb(245,247,250),
        Color.rgb(150,205,235),
        Color.rgb(180,195,215),
        Color.rgb(110,150,205)
    },
    {
        Color.rgb(225,235,247),
        Color.rgb(244,248,253),
        Color.rgb(30,48,70),
        Color.rgb(55,95,145),
        Color.rgb(35,55,80),
        Color.rgb(55,105,155),
        Color.rgb(80,105,130),
        Color.rgb(75,120,175)
    },
    {
        Color.rgb(240,235,247),
        Color.rgb(251,248,253),
        Color.rgb(55,43,70),
        Color.rgb(110,80,145),
        Color.rgb(65,50,80),
        Color.rgb(115,85,155),
        Color.rgb(105,90,120),
        Color.rgb(125,95,165)
    }
};

private final String[] themeNames = {
    "Светлая", "Тёмная", "Синяя", "Фиолетовая"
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
    int color = prefs.getInt(appKeys[index], appDefaults[index]);

    if (index == 2) {
        int bg = rawAppColor(0);
        int card = rawAppColor(1);

        if (contrastRatio(color, bg) < 4.5
                || contrastRatio(color, card) < 4.5) {
            return bestTextColor(bg, card);
        }
    }

    if (index == 3 && contrastRatio(color, rawAppColor(0)) < 4.5) {
        return bestTextColor(rawAppColor(0));
    }

    if (index >= 4 && index <= 6
            && contrastRatio(color, rawAppColor(1)) < 4.5) {
        return bestTextColor(rawAppColor(1));
    }

    return color;
}

private int rawAppColor(int index) {
    return prefs.getInt(appKeys[index], appDefaults[index]);
}

private int widgetColor(int index) {
    return prefs.getInt(widgetKeys[index], widgetDefaults[index]);
}

private double luminance(int color) {
    double r = Color.red(color) / 255.0;
    double g = Color.green(color) / 255.0;
    double b = Color.blue(color) / 255.0;

    r = r <= 0.04045 ? r / 12.92 :
        Math.pow((r + 0.055) / 1.055, 2.4);
    g = g <= 0.04045 ? g / 12.92 :
        Math.pow((g + 0.055) / 1.055, 2.4);
    b = b <= 0.04045 ? b / 12.92 :
        Math.pow((b + 0.055) / 1.055, 2.4);

    return 0.2126 * r + 0.7152 * g + 0.0722 * b;
}

private double contrastRatio(int first, int second) {
    double a = luminance(first);
    double b = luminance(second);
    return (Math.max(a, b) + 0.05) /
           (Math.min(a, b) + 0.05);
}

private int bestTextColor(int... backgrounds) {
    int black = Color.rgb(20,22,26);
    int white = Color.WHITE;

    double blackScore = 100;
    double whiteScore = 100;

    for (int bg : backgrounds) {
        blackScore = Math.min(blackScore, contrastRatio(black, bg));
        whiteScore = Math.min(whiteScore, contrastRatio(white, bg));
    }

    return blackScore >= whiteScore ? black : white;
}

private int dp(int value) {
    return (int)(value *
        getResources().getDisplayMetrics().density + 0.5f);
}

private GradientDrawable background(
    int color, int radius, int strokeColor
) {
    GradientDrawable drawable = new GradientDrawable();
    drawable.setColor(color);
    drawable.setCornerRadius(dp(radius));
    drawable.setStroke(dp(1), strokeColor);
    return drawable;
}

private TextView text(
    String value, int size, int color, boolean bold
) {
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

private void showMainLayout() {
    root = vertical();
    root.setBackgroundColor(appColor(0));

    content = vertical();

    ScrollView scroll = new ScrollView(this);
    scroll.setFillViewport(true);
    scroll.addView(content);

    root.addView(scroll, new LinearLayout.LayoutParams(
        LinearLayout.LayoutParams.MATCH_PARENT, 0, 1
    ));

    bottomMenu = new LinearLayout(this);
    root.addView(bottomMenu, new LinearLayout.LayoutParams(
        LinearLayout.LayoutParams.MATCH_PARENT, dp(66)
    ));

    setContentView(root);
    showTab(currentTab);
}

private void showTab(int tab) {
    currentTab = tab;

    root.setBackgroundColor(appColor(0));
    content.removeAllViews();

    if (tab == 0) {
        showHome();
    } else if (tab == 1) {
        showSchedule();
    } else {
        showSettings();
    }

    updateBottomMenu();
}

private void showHome() {
    content.setPadding(dp(16), dp(18), dp(16), dp(20));

    LinearLayout emblem = vertical();
    emblem.setGravity(Gravity.CENTER);
    emblem.setPadding(dp(16), dp(25), dp(16), dp(25));
    emblem.setBackground(background(appColor(1), 26, appColor(7)));

    TextView icon = text("🎓", 48, appColor(2), true);
    icon.setGravity(Gravity.CENTER);
    emblem.addView(icon);

    TextView number = text("2258", 38, appColor(3), true);
    number.setGravity(Gravity.CENTER);
    emblem.addView(number);

    TextView subtitle = text(
        "РАСПИСАНИЕ ГРУППЫ", 13, appColor(2), true
    );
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
        today.format(DateTimeFormatter.ofPattern(
            "EEEE, d MMMM", new Locale("ru")
        )),
        16, appColor(2), false
    );
    content.addView(date);

    if (day >= 0 && day < 6) {
        addTodayLessons(content, day);
    } else {
        addInfoCard(
            content, "Сегодня выходной",
            "Отдыхай и набирайся сил!"
        );
    }

    Button scheduleButton = new Button(this);
    scheduleButton.setText("РАСПИСАНИЕ НА НЕДЕЛЮ  →");
    scheduleButton.setTextColor(bestTextColor(appColor(7)));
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

        if (subject == null || subject.isEmpty()) {
            continue;
        }

        if (!found) {
            TextView heading = text(
                "ЗАНЯТИЯ СЕГОДНЯ", 17, appColor(3), true
            );
            heading.setPadding(0, dp(18), 0, dp(10));
            parent.addView(heading);
            found = true;
        }

        String room = ScheduleData.getRoom(day, lesson);

        addLessonCard(
            parent,
            lesson + 1,
            subject,
            times[day][lesson],
            room
        );
    }

    if (!found) {
        addInfoCard(
            parent, "Занятий сегодня нет",
            "Можно отдохнуть!"
        );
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

        if (subject == null || subject.isEmpty()) {
            continue;
        }

        count++;

        String room = ScheduleData.getRoom(day, lesson);

        addLessonCard(
            card,
            lesson + 1,
            subject,
            times[day][lesson],
            room
        );
    }

    if (count == 0) {
        card.addView(text("Занятий нет", 14, appColor(2), false));
    }
}

private void addLessonCard(
    LinearLayout parent,
    int number,
    String subject,
    String time,
    String room
) {
    LinearLayout row = vertical();
    row.setPadding(dp(12), dp(10), dp(12), dp(10));
    row.setBackground(background(appColor(0), 14, appColor(7)));

    LinearLayout.LayoutParams params =
        new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        );
    params.bottomMargin = dp(8);
    parent.addView(row, params);

    TextView subjectView = text(
        number + ". " + subject,
        16, appColor(4), true
    );
    row.addView(subjectView);

    TextView timeView = text(
        time, 14, appColor(5), false
    );
    timeView.setPadding(0, dp(5), 0, 0);
    row.addView(timeView);

    TextView roomView = text(
        "Каб. " + room, 14, appColor(6), false
    );
    roomView.setPadding(0, dp(3), 0, 0);
    row.addView(roomView);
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

private void addInfoCard(
    LinearLayout parent, String title, String detail
) {
    LinearLayout card = vertical();
    card.setPadding(dp(15), dp(15), dp(15), dp(15));
    card.setBackground(background(appColor(1), 20, appColor(7)));

    TextView titleView = text(title, 17, appColor(2), true);
    card.addView(titleView);

    TextView detailView = text(detail, 14, appColor(2), false);
    detailView.setPadding(0, dp(7), 0, 0);
    card.addView(detailView);

    addCard(parent, card);
}

private void updateBottomMenu() {
    if (bottomMenu == null) {
        return;
    }

    bottomMenu.removeAllViews();
    bottomMenu.setOrientation(LinearLayout.HORIZONTAL);
    bottomMenu.setGravity(Gravity.CENTER);
    bottomMenu.setPadding(dp(5), dp(7), dp(5), dp(7));
    bottomMenu.setBackground(background(
        appColor(1), 22, appColor(7)
    ));

    String[] labels = {
        "⌂\nГлавная",
        "▦\nРасписание",
        "⚙\nНастройки"
    };

    for (int i = 0; i < 3; i++) {
        final int tab = i;

        TextView button = text(
            labels[i],
            14,
            currentTab == i ? appColor(7) : appColor(2),
            true
        );

        button.setGravity(Gravity.CENTER);
        button.setPadding(0, dp(7), 0, dp(7));
        button.setOnClickListener(v -> showTab(tab));

        bottomMenu.addView(button, new LinearLayout.LayoutParams(
            0, dp(58), 1
        ));
    }
}

private void showSettings() {
    content.setPadding(dp(16), dp(18), dp(16), dp(20));

    TextView heading = text("НАСТРОЙКИ", 25, appColor(2), true);
    heading.setGravity(Gravity.CENTER);
    heading.setPadding(0, dp(10), 0, dp(20));
    content.addView(heading);

    addHeading(content, "ОФОРМЛЕНИЕ");

    for (int i = 0; i < themeNames.length; i++) {
        final int index = i;

        Button themeButton = new Button(this);
        themeButton.setText(themeNames[i]);
        themeButton.setTextColor(
            bestTextColor(themePalettes[i][0])
        );
        themeButton.setBackgroundTintList(
            ColorStateList.valueOf(themePalettes[i][0])
        );

        themeButton.setOnClickListener(v -> {
            SharedPreferences.Editor editor = prefs.edit();

            for (int j = 0; j < appKeys.length; j++) {
                editor.putInt(
                    appKeys[j], themePalettes[index][j]
                );
            }

            editor.apply();
            showTab(2);
        });

        content.addView(themeButton, fullWidthParams());
    }

    addHeading(content, "ЦВЕТА ПРИЛОЖЕНИЯ");

    for (int i = 0; i < appKeys.length; i++) {
        addColorButton(
            content, appLabels[i], appKeys[i], appColor(i)
        );
    }

    addHeading(content, "ЦВЕТА ВИДЖЕТА");

    for (int i = 0; i < widgetKeys.length; i++) {
        addColorButton(
            content, widgetLabels[i], widgetKeys[i],
            widgetColor(i)
        );
    }

    addHeading(content, "ДОПОЛНИТЕЛЬНО");

    Button about = new Button(this);
    about.setText("О ПРИЛОЖЕНИИ");
    about.setTextColor(bestTextColor(appColor(1)));
    about.setBackgroundTintList(
        ColorStateList.valueOf(appColor(1))
    );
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
    button.setTextColor(bestTextColor(color));
    button.setBackgroundTintList(
        ColorStateList.valueOf(color)
    );
    button.setOnClickListener(
        v -> showColorDialog(label, key, color)
    );

    parent.addView(button, fullWidthParams());
}

private void showColorDialog(
    String title, String key, int currentColor
) {
    String[] names = {
        "Белый", "Чёрный", "Светло-серый", "Серый",
        "Тёмно-серый", "Мягкий красный", "Пудровый",
        "Нежно-розовый", "Голубой", "Светло-синий",
        "Мягкий зелёный", "Оливковый", "Персиковый",
        "Лавандовый", "Сиреневый", "Тёмно-синий"
    };

    int[] values = {
        Color.WHITE,
        Color.rgb(25,27,30),
        Color.rgb(225,230,235),
        Color.rgb(145,155,165),
        Color.rgb(65,72,80),
        Color.rgb(190,95,95),
        Color.rgb(225,165,165),
        Color.rgb(235,195,205),
        Color.rgb(125,175,210),
        Color.rgb(95,140,190),
        Color.rgb(115,160,130),
        Color.rgb(155,155,105),
        Color.rgb(220,165,130),
        Color.rgb(165,145,195),
        Color.rgb(135,110,165),
        Color.rgb(45,65,100)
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

            for (String widgetKey : widgetKeys) {
                if (widgetKey.equals(key)) {
                    updateWidgets();
                    break;
                }
            }

            showTab(2);
        })
        .setNegativeButton("Отмена", null)
        .show();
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

private void showAbout() {
    new AlertDialog.Builder(this)
        .setTitle("О ПРИЛОЖЕНИИ")
        .setMessage(
            "Расписание группы 2258\n\n" +
            "Автоматическое чередование недель А и Б.\n" +
            "Уведомления о нача
