package ru.edu.pr02;

public class TimesheetAnalyzer {
    private static final int DAYS = 5;
    private static final int MAX_DAILY = 16;
    private static final int NORM_DAILY = 8;
    private static final int NORM_WEEKLY = 40;

    // Вариант 9 (Часть А): допускаются ведущие нули (^0*[0-9]+$), но без пробелов и знаков
    public static int[] parseHours(String line) {
        if (line == null) {
            throw new IllegalArgumentException("Ошибка: структура -- ожидалось 5 значений, получено null");
        }
        String[] parts = line.split(";", -1);
        if (parts.length != DAYS) {
            throw new IllegalArgumentException("Ошибка: структура -- ожидалось 5 значений, получено " + parts.length);
        }
        int[] result = new int[DAYS];
        for (int i = 0; i < DAYS; i++) {
            int pos = i + 1;
            String p = parts[i];
            if (!p.matches("^0*[0-9]+$")) {
                throw new IllegalArgumentException("Ошибка: позиция " + pos + " -- недопустимый формат \"" + p + "\"");
            }
            int v;
            try {
                v = Integer.parseInt(p);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Ошибка: позиция " + pos + " -- число вне допустимого диапазона");
            }
            if (v < 0 || v > MAX_DAILY) {
                throw new IllegalArgumentException("Ошибка: позиция " + pos + " -- значение " + v + " вне диапазона [0, 16]");
            }
            result[i] = v;
        }
        return result;
    }

    public static int total(int[] hours) {
        checkHours(hours);
        int sum = 0;
        for (int h : hours) sum += h;
        return sum;
    }

    public static double average(int[] hours) {
        checkHours(hours);
        return Math.round(((double) total(hours) / DAYS) * 100.0) / 100.0;
    }

    public static int overtimeDays(int[] hours) {
        checkHours(hours);
        int cnt = 0;
        for (int h : hours) {
            if (h > NORM_DAILY) cnt++;
        }
        return cnt;
    }

    public static int weeklyOvertime(int[] hours) {
        checkHours(hours);
        return Math.max(0, total(hours) - NORM_WEEKLY);
    }

    // Вариант 9 (Часть Б): человекочитаемая строка табеля
    public static String addFormattedTimesheet(int[] hours) {
        checkHours(hours);
        return "Пн:" + hours[0]
                + ", Вт:" + hours[1]
                + ", Ср:" + hours[2]
                + ", Чт:" + hours[3]
                + ", Пт:" + hours[4];
    }

    private static void checkHours(int[] hours) {
        if (hours == null || hours.length != DAYS) {
            throw new IllegalArgumentException("Ошибка: массив часов должен содержать 5 элементов");
        }
        for (int i = 0; i < hours.length; i++) {
            if (hours[i] < 0 || hours[i] > MAX_DAILY) {
                throw new IllegalArgumentException("Ошибка: позиция " + (i + 1) + " -- вне диапазона [0, 16]");
            }
        }
    }
}
