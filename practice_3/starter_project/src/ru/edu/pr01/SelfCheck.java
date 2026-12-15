package ru.edu.pr01;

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
        if (ok) { passed++; System.out.println("[PASS] " + name); }
        else { failed++; System.out.println("[FAIL] " + name); }
    }

    private static boolean eq(double a, double b) {
        return Math.abs(a - b) < 0.01;
    }

    private static void runUnitTests() {
        check("T01 Базовая сумма 12 * 2490.50 = 29886.00", eq(OrderCalculator.calcBaseSum(12, 2490.50), 29886.00));
        check("T02 Итого 2 * 100 - 10% + 20% = 216.00", eq(OrderCalculator.calcFinalTotal(2, 100.0, 10.0), 216.00));
        check("T03 Нижние границы (1, 0.01, 0)", OrderCalculator.isOrderValid(1, 0.01, 0.0));
        check("T04 Верхние границы (10000, 5000000, 30)", OrderCalculator.isOrderValid(10000, 5000000.0, 30.0));
        check("T05 quantity=0 -> false", !OrderCalculator.isOrderValid(0, 100, 5));
        check("T06 quantity=10001 -> false", !OrderCalculator.isOrderValid(10001, 100, 5));
        check("T07 price=0 -> false", !OrderCalculator.isOrderValid(5, 0, 5));
        check("T08 price > 5000000 -> false", !OrderCalculator.isOrderValid(5, 5000000.01, 5));
        check("T09 discount < 0 -> false", !OrderCalculator.isOrderValid(5, 100, -0.1));
        check("T10 discount > 30 -> false", !OrderCalculator.isOrderValid(5, 100, 30.1));

        boolean threw = false;
        try { OrderCalculator.calcFinalTotal(0, 100, 5); } catch (IllegalArgumentException e) { threw = true; }
        check("T11 calcFinalTotal бросает IAE на невалидных данных", threw);

        // Порог бесплатной обработки 35 000 руб. (25T1069 -> 69 mod 8 + 1 = 6)
        check("T12 Бесплатная обработка при сумме 35000.00 -> 0.0",
                eq(OrderCalculator.calcProcessingFee(35000.0), 0.0));
        check("T13 Платная обработка при сумме 34999.99 -> 500.0",
                eq(OrderCalculator.calcProcessingFee(34999.99), 500.0));
        check("T14 Полный расчёт выше порога (10 * 4000 -> 48000.00)",
                eq(OrderCalculator.calcFinalTotalWithProcessing(10, 4000.0, 0.0), 48000.00));
        check("T15 Полный расчёт ниже порога (10 * 2000 -> 24500.00)",
                eq(OrderCalculator.calcFinalTotalWithProcessing(10, 2000.0, 0.0), 24500.00));
    }

    private static void runCsv(Path csv) {
        System.out.println("\n--- Data-driven check: " + csv + " ---");
        if (!Files.exists(csv)) return;
        int total = 0, valid = 0, err = 0;
        try {
            List<String> lines = Files.readAllLines(csv, StandardCharsets.UTF_8);
            for (int i = 1; i < lines.size(); i++) {
                String line = lines.get(i).trim();
                if (line.isEmpty()) continue;
                total++;
                String[] c = line.split(";", -1);
                if (c.length < 3 || c[0].isBlank() || c[1].isBlank() || c[2].isBlank()) {
                    err++;
                    System.out.println("Row " + i + ": '" + line + "' -> ERROR (blank)");
                    continue;
                }
                try {
                    int q = Integer.parseInt(c[0].trim());
                    double p = Double.parseDouble(c[1].trim());
                    double d = Double.parseDouble(c[2].trim());
                    if (!OrderCalculator.isOrderValid(q, p, d)) {
                        err++;
                        System.out.println("Row " + i + ": '" + line + "' -> ERROR (range)");
                    } else {
                        valid++;
                        System.out.printf(Locale.US, "Row %d: '%s' -> OK (total=%.2f)%n",
                                i, line, OrderCalculator.calcFinalTotalWithProcessing(q, p, d));
                    }
                } catch (NumberFormatException e) {
                    err++;
                    System.out.println("Row " + i + ": '" + line + "' -> ERROR (format)");
                }
            }
            System.out.println("CSV Summary: total=" + total + ", valid=" + valid + ", rejected=" + err);
        } catch (Exception e) {
            System.out.println("CSV Error: " + e.getMessage());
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
                System.out.println("\nИнтерактивный режим (qty;price;disc) или 'exit':");
                while (sc.hasNextLine()) {
                    String s = sc.nextLine().trim();
                    if ("exit".equalsIgnoreCase(s)) break;
                    String[] p = s.split(";", -1);
                    if (p.length != 3) continue;
                    try {
                        System.out.printf(Locale.US, "Итого: %.2f руб.%n",
                                OrderCalculator.calcFinalTotalWithProcessing(
                                        Integer.parseInt(p[0].trim()), Double.parseDouble(p[1].trim()), Double.parseDouble(p[2].trim())));
                    } catch (Exception e) {
                        System.out.println("Ошибка: " + e.getMessage());
                    }
                }
            }
        }
    }
}
