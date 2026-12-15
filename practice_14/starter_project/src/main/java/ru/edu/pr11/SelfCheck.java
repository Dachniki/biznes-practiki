package ru.edu.pr11;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

public class SelfCheck {
    private static int passed = 0;
    private static int failed = 0;

    private static void check(String name, boolean ok) {
        if (ok) {
            passed++;
            System.out.println("[PASS] " + name);
        } else {
            failed++;
            System.out.println("[FAIL] " + name);
        }
    }

    private static boolean eq(double a, double b) {
        return Math.abs(a - b) < 0.01;
    }

    private static boolean throwsIAE(Runnable r) {
        try {
            r.run();
            return false;
        } catch (IllegalArgumentException e) {
            return true;
        }
    }

    // Вариант 9 (Часть Б): параметризованная проверка граничных случаев KPI и потолка 20000
    public static boolean addParameterizedBoundaryTest() {
        BonusCalculator calc = new BonusCalculator();
        double[][] cases = {
                {100_000.0, 79.99, 4, 2, 5_000.0},
                {100_000.0, 80.00, 4, 2, 15_000.0},
                {100_000.0, 80.00, 5, 2, 20_000.0},
                {100_000.0, 80.00, 5, 6, 20_000.0},
                {200_000.0, 80.00, 4, 2, 20_000.0}
        };
        for (double[] c : cases) {
            double actual = calc.calculate(new EmployeePerformance(c[0], c[1], (int) c[2], (int) c[3]));
            if (!eq(actual, c[4])) {
                return false;
            }
        }
        return true;
    }

    private static void runUnitTests() {
        BonusCalculator calc = new BonusCalculator();
        EmployeePerformance demo = new EmployeePerformance(100_000.0, 80.0, 4, 2);
        System.out.println("DEMO EmployeePerformance: " + demo + " -> bonus=" + calc.calculate(demo));

        check("T01 EmployeePerformance record creation", demo.salary() == 100_000.0);
        check("T02 kpi=80, rating=4, years=2 -> 15000.0", eq(calc.calculate(demo), 15_000.0));
        check("T03 kpi=79.99 -> 5000.0", eq(calc.calculate(new EmployeePerformance(100_000.0, 79.99, 4, 2)), 5_000.0));
        check("T04 kpi=80.00 -> 15000.0 (R3)", eq(calc.calculate(new EmployeePerformance(100_000.0, 80.0, 4, 2)), 15_000.0));
        check("T05 rating=5 -> 20000.0", eq(calc.calculate(new EmployeePerformance(100_000.0, 80.0, 5, 2)), 20_000.0));
        check("T06 years=6 -> 17000.0", eq(calc.calculate(new EmployeePerformance(100_000.0, 80.0, 4, 6)), 17_000.0));
        // Тест 7 адаптирован под Вариант 9: 22000 ограничивается потолком 20000
        check("T07 [V9-A] kpi=80, rating=5, years=6 -> 20000.0 (ограничение max=20000)",
                eq(calc.calculate(new EmployeePerformance(100_000.0, 80.0, 5, 6)), 20_000.0));

        check("T08 salary=-1 -> IAE", throwsIAE(() -> calc.calculate(new EmployeePerformance(-1, 80, 4, 2))));
        check("T09 kpi=-1 -> IAE", throwsIAE(() -> calc.calculate(new EmployeePerformance(100_000, -1, 4, 2))));
        check("T10 rating=0 -> IAE", throwsIAE(() -> calc.calculate(new EmployeePerformance(100_000, 80, 0, 2))));
        check("T11 rating=6 -> IAE", throwsIAE(() -> calc.calculate(new EmployeePerformance(100_000, 80, 6, 2))));
        check("T12 years=-1 -> IAE", throwsIAE(() -> calc.calculate(new EmployeePerformance(100_000, 80, 4, -1))));
        check("T13 salary=0 -> 0.0", eq(calc.calculate(new EmployeePerformance(0, 80, 5, 6)), 0.0));

        check("T14 Независимость вычислений (R4)",
                eq(new BonusCalculator().calculate(demo), 15_000.0)
                        && eq(new BonusCalculator().calculate(new EmployeePerformance(50_000, 70, 3, 1)), 2_500.0));
        check("T15 Изолированная проверка kpi=101 -> IAE (R5)",
                throwsIAE(() -> calc.calculate(new EmployeePerformance(100_000, 101, 4, 2))));
        check("T16 Параметризованный набор KPI (R3)", addParameterizedBoundaryTest());
        check("T17 null EmployeePerformance -> IAE", throwsIAE(() -> calc.calculate(null)));
        check("T18 Композиция коэффициентов (kpi=80, rating=4, years=6 -> 17000)",
                eq(calc.calculate(new EmployeePerformance(100_000, 80, 4, 6)), 17_000.0));

        // 19-22: Вариант 9
        check("T19 [V9-A] Премия ровно 20000.0 не обрезается",
                eq(calc.calculate(new EmployeePerformance(100_000, 80, 5, 2)), 20_000.0));
        check("T20 [V9-A] Расчёт свыше 20000.0 (30000.0) обрезается до 20000.0",
                eq(calc.calculate(new EmployeePerformance(200_000, 80, 4, 2)), 20_000.0));
        check("T21 [V9-B] addParameterizedBoundaryTest возвращает true на всех граничных точках",
                addParameterizedBoundaryTest());
        check("T22 [V9-B] Малая зарплата не затронута потолком (20000 * 0.22 = 4400.0)",
                eq(calc.calculate(new EmployeePerformance(20_000, 80, 5, 6)), 4_400.0));
    }

    private static void runCsv(Path csv) {
        System.out.println("\n--- Data-driven check: " + csv + " ---");
        if (!Files.exists(csv)) return;
        BonusCalculator calc = new BonusCalculator();
        int total = 0;
        int matched = 0;
        try {
            List<String> lines = Files.readAllLines(csv, StandardCharsets.UTF_8);
            for (int i = 1; i < lines.size(); i++) {
                String line = lines.get(i).trim();
                if (line.isEmpty()) continue;
                total++;
                String[] p = line.split(";", -1);
                String expected = p[4].trim();
                String actual;
                try {
                    double b = calc.calculate(new EmployeePerformance(
                            Double.parseDouble(p[0].trim()),
                            Double.parseDouble(p[1].trim()),
                            Integer.parseInt(p[2].trim()),
                            Integer.parseInt(p[3].trim())));
                    actual = String.format(Locale.US, "%.2f", b);
                    if (!"ERROR".equals(expected) && eq(b, Double.parseDouble(expected))) matched++;
                } catch (IllegalArgumentException e) {
                    actual = "ERROR";
                    if ("ERROR".equals(expected)) matched++;
                }
                System.out.println("Row " + i + ": " + line + " -> " + actual);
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
                BonusCalculator calc = new BonusCalculator();
                Scanner sc = new Scanner(System.in, StandardCharsets.UTF_8);
                System.out.println("\nИнтерактивный режим (salary;kpi;rating;years) или 'exit':");
                while (sc.hasNextLine()) {
                    String s = sc.nextLine().trim();
                    if (s.isEmpty() || "exit".equalsIgnoreCase(s)) break;
                    String[] p = s.split(";", -1);
                    if (p.length != 4) continue;
                    try {
                        double res = calc.calculate(new EmployeePerformance(
                                Double.parseDouble(p[0].trim()), Double.parseDouble(p[1].trim()),
                                Integer.parseInt(p[2].trim()), Integer.parseInt(p[3].trim())));
                        System.out.printf(Locale.US, "Премия: %.2f%n", res);
                    } catch (Exception e) {
                        System.out.println("Ошибка: " + e.getMessage());
                    }
                }
            }
        }
    }
}
