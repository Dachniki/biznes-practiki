package ru.edu.pr02;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

public class SelfCheck {
    private static int passed = 0;
    private static int failed = 0;

    private static void check(String name, boolean ok) {
        if (ok) { passed++; System.out.println("[PASS] " + name); }
        else { failed++; System.out.println("[FAIL] " + name); }
    }

    private static String errMsg(String s) {
        try { TimesheetAnalyzer.parseHours(s); return null; }
        catch (IllegalArgumentException e) { return e.getMessage(); }
    }

    private static void runUnitTests() {
        int[] demo = TimesheetAnalyzer.parseHours("8;9;10;8;8");
        System.out.println("DEMO: " + TimesheetAnalyzer.addFormattedTimesheet(demo)
                + " | total=" + TimesheetAnalyzer.total(demo)
                + ", avg=" + TimesheetAnalyzer.average(demo));

        check("T01 parseHours стандарт", Arrays.equals(demo, new int[]{8, 9, 10, 8, 8}));
        check("T02 parseHours границы 0 и 16", Arrays.equals(TimesheetAnalyzer.parseHours("0;16;0;8;16"), new int[]{0, 16, 0, 8, 16}));
        check("T03 parseHours 4 значения -> структура", errMsg("8;8;8;8").contains("структура"));
        check("T04 parseHours 6 значений -> структура", errMsg("8;8;8;8;8;8").contains("структура"));
        check("T05 parseHours 17 -> позиция 2", errMsg("8;17;8;8;8").contains("позиция 2"));
        check("T06 parseHours 8.5 -> позиция 3", errMsg("8;8;8.5;8;8").contains("позиция 3"));
        // Тест 7 адаптирован под Вариант 9: ведущий ноль допускается!
        check("T07 [V9-A] parseHours с ведущим нулём 08;8;8;8;8 -> {8,8,8,8,8}",
                Arrays.equals(TimesheetAnalyzer.parseHours("08;8;8;8;8"), new int[]{8, 8, 8, 8, 8}));

        check("T08 total(8,8,8,8,8) == 40", TimesheetAnalyzer.total(new int[]{8, 8, 8, 8, 8}) == 40);
        check("T09 total(0,0,0,0,0) == 0", TimesheetAnalyzer.total(new int[]{0, 0, 0, 0, 0}) == 0);
        check("T10 total с выходными == 30", TimesheetAnalyzer.total(new int[]{0, 8, 10, 0, 12}) == 30);

        check("T11 average(8,8,8,8,8) == 8.0", Math.abs(TimesheetAnalyzer.average(new int[]{8, 8, 8, 8, 8}) - 8.0) < 0.001);
        check("T12 average(7,8,9,8,9) == 8.2", Math.abs(TimesheetAnalyzer.average(new int[]{7, 8, 9, 8, 9}) - 8.2) < 0.001);
        check("T13 average(0,8,8,8,8) == 6.4", Math.abs(TimesheetAnalyzer.average(new int[]{0, 8, 8, 8, 8}) - 6.4) < 0.001);

        check("T14 overtimeDays без переработки == 0", TimesheetAnalyzer.overtimeDays(new int[]{8, 8, 8, 8, 8}) == 0);
        check("T15 overtimeDays пограничное 8 vs 9 == 3", TimesheetAnalyzer.overtimeDays(new int[]{8, 9, 8, 10, 16}) == 3);
        check("T16 overtimeDays все 16 == 5", TimesheetAnalyzer.overtimeDays(new int[]{16, 16, 16, 16, 16}) == 5);

        check("T17 weeklyOvertime 40ч == 0", TimesheetAnalyzer.weeklyOvertime(new int[]{8, 8, 8, 8, 8}) == 0);
        check("T18 weeklyOvertime 43ч == 3", TimesheetAnalyzer.weeklyOvertime(new int[]{8, 9, 10, 8, 8}) == 3);
        check("T19 weeklyOvertime 32ч == 0", TimesheetAnalyzer.weeklyOvertime(new int[]{8, 8, 8, 8, 0}) == 0);

        // 20-23: Вариант 9 (Часть А и Часть Б)
        check("T20 [V9-A] parseHours ведущие нули разных длин '00;08;016;001;0'",
                Arrays.equals(TimesheetAnalyzer.parseHours("00;08;016;001;0"), new int[]{0, 8, 16, 1, 0}));

        String e017 = errMsg("017;8;8;8;8");
        String eSpace = errMsg(" 8;8;8;8;8");
        String eNeg = errMsg("-3;8;8;8;8");
        check("T21 [V9-A] 017 -> диапазон [0,16]; пробел и -3 -> ошибка формата",
                e017.contains("позиция 1") && e017.contains("[0, 16]")
                        && eSpace.contains("позиция 1") && eNeg.contains("позиция 1"));

        check("T22 [V9-B] addFormattedTimesheet типовой формат",
                "Пн:8, Вт:9, Ср:10, Чт:8, Пт:8".equals(TimesheetAnalyzer.addFormattedTimesheet(demo)));

        boolean badNull = false;
        try { TimesheetAnalyzer.addFormattedTimesheet(null); } catch (IllegalArgumentException e) { badNull = true; }
        check("T23 [V9-B] addFormattedTimesheet границы (0 и 16) и null -> IAE",
                "Пн:0, Вт:0, Ср:0, Чт:0, Пт:0".equals(TimesheetAnalyzer.addFormattedTimesheet(new int[]{0, 0, 0, 0, 0}))
                        && "Пн:16, Вт:16, Ср:16, Чт:16, Пт:16".equals(TimesheetAnalyzer.addFormattedTimesheet(new int[]{16, 16, 16, 16, 16}))
                        && badNull);
    }

    private static void runCsv(Path csv) {
        System.out.println("\n--- Data-driven check: " + csv + " ---");
        if (!Files.exists(csv)) return;
        int total = 0, matched = 0;
        try {
            List<String> lines = Files.readAllLines(csv, StandardCharsets.UTF_8);
            for (int i = 1; i < lines.size(); i++) {
                String line = lines.get(i).replace("\r", "");
                if (line.isBlank()) continue;
                total++;
                String[] parts = line.split("\\|", -1);
                String raw = "EMPTY".equals(parts[0]) ? "" : parts[0];
                String expected = parts[1].trim();
                try {
                    int[] h = TimesheetAnalyzer.parseHours(raw);
                    String actual = String.format(Locale.US, "OK:sum=%d,avg=%.2f,od=%d,wo=%d",
                            TimesheetAnalyzer.total(h), TimesheetAnalyzer.average(h),
                            TimesheetAnalyzer.overtimeDays(h), TimesheetAnalyzer.weeklyOvertime(h));
                    if (actual.equals(expected)) matched++;
                    System.out.println("Row " + i + ": [" + parts[0] + "] -> " + TimesheetAnalyzer.addFormattedTimesheet(h) + " | " + actual);
                } catch (IllegalArgumentException e) {
                    if (expected.startsWith("ERROR:") && e.getMessage().contains(expected.substring(6))) matched++;
                    System.out.println("Row " + i + ": [" + parts[0] + "] -> " + e.getMessage());
                }
            }
            System.out.println("CSV Summary: " + matched + " / " + total + " MATCH");
        } catch (Exception e) {
            System.out.println("CSV error: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        runUnitTests();
        System.out.println("\nUNIT TESTS SUMMARY: " + passed + " / " + (passed + failed) + " PASS");
        if (failed > 0) System.exit(1);

        Path csv = Path.of("data", "sample.csv");
        if (!Files.exists(csv)) csv = Path.of("..", "data", "sample.csv");
        runCsv(csv);

        for (String arg : args) {
            if ("--interactive".equals(arg)) {
                Scanner sc = new Scanner(System.in, StandardCharsets.UTF_8);
                System.out.println("\nИнтерактивный режим (5 чисел через ';') или 'exit':");
                while (sc.hasNextLine()) {
                    String s = sc.nextLine();
                    if (s.isBlank() || "exit".equalsIgnoreCase(s.trim())) break;
                    try {
                        int[] h = TimesheetAnalyzer.parseHours(s);
                        System.out.println(TimesheetAnalyzer.addFormattedTimesheet(h)
                                + " | sum=" + TimesheetAnalyzer.total(h)
                                + ", avg=" + TimesheetAnalyzer.average(h));
                    } catch (Exception e) {
                        System.out.println(e.getMessage());
                    }
                }
            }
        }
    }
}
