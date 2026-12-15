package ru.schedule2258;

import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.TimeZone;

public class ScheduleData {

    private static final String[][][] SCHEDULE_A = {
        {
            "", "", "",
            "История", "Математика", "Биология"
        },
        {
            "", "", "",
            "Литература", "Физика", "Химия"
        },
        {
            "", "", "",
            "Химия", "ОБиЗР", "Иностранный язык"
        },
        {
            "", "", "",
            "Математика", "Обществознание", ""
        },
        {
            "Информатика", "География", "Русский язык",
            "", "", ""
        },
        {
            "Литература", "Физ-ра", "История",
            "Физика", "Математика", ""
        },
        {"", "", "", "", "", ""}
    };

    private static final String[][][] ROOMS_A = {
        {"", "", "", "221", "308", "101"},
        {"", "", "", "305", "221", "307"},
        {"", "", "", "307", "101", "202"},
        {"", "", "", "301", "306", ""},
        {"212", "104", "305", "", "", ""},
        {"221", "спортзал", "221", "101", "309", ""},
        {"", "", "", "", "", ""}
    };

    private static final String[][][] SCHEDULE_B = {
        {
            "Биология", "Математика", "История",
            "", "", ""
        },
        {
            "Химия", "Физика", "Литература",
            "", "", ""
        },
        {
            "Иностранный язык", "ОБиЗР", "Химия",
            "", "", ""
        },
        {
            "", "Обществознание", "Математика",
            "", "", ""
        },
        {
            "", "", "", "Русский язык", "География", "Информатика"
        },
        {
            "", "Математика", "Физика",
            "История", "Физ-ра", "Литература"
        },
        {"", "", "", "", "", ""}
    };

    private static final String[][][] ROOMS_B = {
        {"221", "308", "221", "", "", ""},
        {"307", "221", "305", "", "", ""},
        {"202", "101", "307", "", "", ""},
        {"", "306", "301", "", "", ""},
        {"", "", "", "305", "104", "212"},
        {"", "309", "101", "221", "спортзал", "221"},
        {"", "", "", "", "", ""}
    };

    public static boolean isWeekB() {
        Calendar now = Calendar.getInstance();

        Calendar currentMonday = new GregorianCalendar(
            TimeZone.getTimeZone("UTC")
        );
        currentMonday.clear();
        currentMonday.set(
            now.get(Calendar.YEAR),
            now.get(Calendar.MONTH),
            now.get(Calendar.DAY_OF_MONTH)
        );

        int day = currentMonday.get(Calendar.DAY_OF_WEEK);
        int shift = (day == Calendar.SUNDAY) ? -6 : Calendar.MONDAY - day;

        currentMonday.add(Calendar.DAY_OF_MONTH, shift);

        Calendar anchorMonday = new GregorianCalendar(
            TimeZone.getTimeZone("UTC")
        );
        anchorMonday.clear();
        anchorMonday.set(2026, Calendar.DECEMBER, 14);

        long weeks = (currentMonday.getTimeInMillis()
                - anchorMonday.getTimeInMillis())
                / (7L * 24 * 60 * 60 * 1000);

        return Math.floorMod(weeks, 2) != 0;
    }

    public static String getSubject(int day, int lesson) {
        return (isWeekB() ? SCHEDULE_B : SCHEDULE_A)[day][lesson];
    }

    public static String getRoom(int day, int lesson) {
        return (isWeekB() ? ROOMS_B : ROOMS_A)[day][lesson];
    }
}
