package ru.schedule2258;

import java.time.LocalDate;
import java.time.DayOfWeek;
import java.time.temporal.ChronoUnit;

public class ScheduleData {

    private static final String[][] SCHEDULE_A = {
        {"", "", "", "История", "Математика", "Биология"},
        {"", "", "", "Литература", "Физика", "Химия"},
        {"", "", "", "Химия", "ОБиЗР", "Иностранный язык"},
        {"", "", "", "Математика", "Обществознание", ""},
        {"Информатика", "География", "Русский язык", "", "", ""},
        {"Литература", "Физ-ра", "История", "Физика", "Математика", ""},
        {"", "", "", "", "", ""}
    };

    private static final String[][] ROOMS_A = {
        {"", "", "", "221", "308", "101"},
        {"", "", "", "305", "221", "307"},
        {"", "", "", "307", "101", "202"},
        {"", "", "", "301", "306", ""},
        {"212", "104", "305", "", "", ""},
        {"221", "спортзал", "221", "101", "309", ""},
        {"", "", "", "", "", ""}
    };

    private static final String[][] SCHEDULE_B = {
        {"Биология", "Математика", "История", "", "", ""},
        {"Химия", "Физика", "Литература", "Иностранный язык", "", ""},
        {"Иностранный язык", "ОБиЗР", "Химия", "", "", ""},
        {"", "Обществознание", "Математика", "Информатика", "", ""},
        {"", "", "", "Русский язык", "География", ""},
        {"", "Математика", "Физика", "История", "Физ-ра", "Литература"},
        {"", "", "", "", "", ""}
    };

    private static final String[][] ROOMS_B = {
        {"101", "308", "221", "", "", ""},
        {"307", "221", "305", "202", "", ""},
        {"202", "101", "307", "", "", ""},
        {"", "306", "301", "212", "", ""},
        {"", "", "", "305", "104", ""},
        {"", "309", "101", "221", "с/з", "221"},
        {"", "", "", "", "", ""}
    };

    public static boolean isWeekB() {
        return isWeekB(LocalDate.now());
    }

    public static boolean isWeekB(LocalDate date) {
        LocalDate currentMonday = date.with(DayOfWeek.MONDAY);
        LocalDate anchorMonday = LocalDate.of(2026, 12, 14);

        long weeks = ChronoUnit.WEEKS.between(
            anchorMonday, currentMonday
        );

        return Math.floorMod(weeks, 2) != 0;
    }

    public static String getSubject(int day, int lesson) {
        return getSubject(LocalDate.now(), day, lesson);
    }

    public static String getSubject(
            LocalDate date, int day, int lesson) {

        return (isWeekB(date) ? SCHEDULE_B : SCHEDULE_A)[day][lesson];
    }

    public static String getRoom(int day, int lesson) {
        return getRoom(LocalDate.now(), day, lesson);
    }

    public static String getRoom(
            LocalDate date, int day, int lesson) {

        return (isWeekB(date) ? ROOMS_B : ROOMS_A)[day][lesson];
    }
}
