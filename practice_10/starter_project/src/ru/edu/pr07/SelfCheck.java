package ru.edu.pr07;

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
        return Math.abs(a - b) < 0.001;
    }

    private static boolean throwsIAE(Runnable r) {
        try {
            r.run();
            return false;
        } catch (IllegalArgumentException e) {
            return true;
        }
    }

    private static void runUnitTests() {
        DeliveryPolicyFactory factory = new DeliveryPolicyFactory();
        DeliveryService service = new DeliveryService(factory);
        PickupPolicy pickup = new PickupPolicy();
        StandardCourierPolicy standard = new StandardCourierPolicy();
        ExpressPolicy express = new ExpressPolicy();
        ScheduledPolicy scheduled = new ScheduledPolicy();

        DeliveryRequest demo = new DeliveryRequest(DeliveryType.STANDARD, 12, 4.5, 12000);
        System.out.println("DEMO DeliveryRequest: " + demo + " -> cost=" + service.calculate(demo));

        check("T01 PickupPolicy.supports", pickup.supports(new DeliveryRequest(DeliveryType.PICKUP, 50, 30, 50000)));
        check("T02 PickupPolicy.calculateCost == 0.0", eq(pickup.calculateCost(demo), 0.0));
        check("T03 StandardCourierPolicy.supports(STANDARD, 15kg)",
                standard.supports(new DeliveryRequest(DeliveryType.STANDARD, 12, 15, 1000)));
        check("T04 StandardCourierPolicy.supports(EXPRESS) -> false",
                !standard.supports(new DeliveryRequest(DeliveryType.EXPRESS, 12, 5, 1000)));
        check("T05 StandardCourierPolicy.supports(25kg) -> false",
                !standard.supports(new DeliveryRequest(DeliveryType.STANDARD, 12, 25, 1000)));
        check("T06 StandardCourierPolicy.calculateCost(12km) == 600.0", eq(standard.calculateCost(demo), 600.0));
        check("T07 StandardCourierPolicy.calculateCost(5km) == 500.0",
                eq(standard.calculateCost(new DeliveryRequest(DeliveryType.STANDARD, 5, 1, 500)), 500.0));

        check("T08 ExpressPolicy.supports(5kg)",
                express.supports(new DeliveryRequest(DeliveryType.EXPRESS, 5, 5, 1000)));
        check("T09 ExpressPolicy.supports(15kg) -> false",
                !express.supports(new DeliveryRequest(DeliveryType.EXPRESS, 5, 15, 1000)));
        check("T10 ExpressPolicy.calculateCost(5, 1.2, 4000) == 1040.0",
                eq(express.calculateCost(new DeliveryRequest(DeliveryType.EXPRESS, 5, 1.2, 4000)), 1040.0));
        check("T11 ExpressPolicy.calculateCost(20, 5, 10000) == 2100.0",
                eq(express.calculateCost(new DeliveryRequest(DeliveryType.EXPRESS, 20, 5, 10000)), 2100.0));

        check("T12 Factory.get(STANDARD)", factory.get(DeliveryType.STANDARD) instanceof StandardCourierPolicy);
        check("T13 Factory.get(EXPRESS)", factory.get(DeliveryType.EXPRESS) instanceof ExpressPolicy);
        check("T14 Factory.get(PICKUP)", factory.get(DeliveryType.PICKUP) instanceof PickupPolicy);

        check("T15 DeliveryService.calculate(STANDARD, 12, 4.5, 12000) == 600.0",
                eq(service.calculate(demo), 600.0));
        check("T16 DeliveryService.calculate(STANDARD, 25kg) -> IAE",
                throwsIAE(() -> service.calculate(new DeliveryRequest(DeliveryType.STANDARD, 10, 25, 5000))));
        check("T17 DeliveryService.calculate(PICKUP) == 0.0",
                eq(service.calculate(new DeliveryRequest(DeliveryType.PICKUP, 0, 10, 8000)), 0.0));
        check("T18 DeliveryService.calculate(EXPRESS, 5, 1.2, 4000) == 1040.0",
                eq(service.calculate(new DeliveryRequest(DeliveryType.EXPRESS, 5, 1.2, 4000)), 1040.0));

        // Тесты Варианта 9 (Часть А и Часть Б)
        check("T19 [V9-A] Factory.get(SCHEDULED) и ScheduledPolicy поддерживает любой вес/дистанцию",
                factory.get(DeliveryType.SCHEDULED) instanceof ScheduledPolicy
                        && scheduled.supports(new DeliveryRequest(DeliveryType.SCHEDULED, 250, 100, 1000)));

        check("T20 [V9-A] ScheduledPolicy cost = distance * 40 (25km -> 1000.0, 0km -> 0.0)",
                eq(service.calculate(new DeliveryRequest(DeliveryType.SCHEDULED, 25, 80, 5000)), 1000.0)
                        && eq(service.calculate(new DeliveryRequest(DeliveryType.SCHEDULED, 0, 10, 500)), 0.0));

        DeliveryRequest heavyStd = new DeliveryRequest(DeliveryType.STANDARD, 15, 50, 2000);
        check("T21 [V9-B] addScheduledCost принудительно считает как SCHEDULED (15 * 40 = 600.0)",
                eq(DeliveryService.addScheduledCost(service, heavyStd), 600.0));

        check("T22 [V9-B] addScheduledCost проверяет null-аргументы",
                throwsIAE(() -> DeliveryService.addScheduledCost(null, heavyStd))
                        && throwsIAE(() -> DeliveryService.addScheduledCost(service, null)));
    }

    private static void runCsv(DeliveryService service, Path csv) {
        System.out.println("\n--- Data-driven check: " + csv + " ---");
        if (!Files.exists(csv)) {
            return;
        }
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
                    DeliveryRequest r = new DeliveryRequest(
                            DeliveryType.valueOf(p[0].trim()),
                            Double.parseDouble(p[1].trim()),
                            Double.parseDouble(p[2].trim()),
                            Double.parseDouble(p[3].trim()));
                    actual = String.format(Locale.US, "OK:cost=%.1f", service.calculate(r));
                } catch (Exception e) {
                    actual = "SKIP";
                }
                if (actual.equals(expected) || (expected.startsWith("SKIP:") && "SKIP".equals(actual))) {
                    matched++;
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

        DeliveryService service = new DeliveryService(new DeliveryPolicyFactory());
        Path csv = Path.of("data", "sample.csv");
        if (!Files.exists(csv)) csv = Path.of("..", "data", "sample.csv");
        runCsv(service, csv);

        for (String arg : args) {
            if ("--interactive".equals(arg)) {
                Scanner sc = new Scanner(System.in, StandardCharsets.UTF_8);
                System.out.println("\nИнтерактивный режим (TYPE;dist;weight;amount) или 'exit':");
                while (sc.hasNextLine()) {
                    String s = sc.nextLine().trim();
                    if (s.isEmpty() || "exit".equalsIgnoreCase(s)) break;
                    String[] p = s.split(";", -1);
                    if (p.length != 4) continue;
                    try {
                        DeliveryRequest r = new DeliveryRequest(
                                DeliveryType.valueOf(p[0].trim().toUpperCase()),
                                Double.parseDouble(p[1].trim()),
                                Double.parseDouble(p[2].trim()),
                                Double.parseDouble(p[3].trim()));
                        System.out.printf(Locale.US, "Стоимость: %.2f%n", service.calculate(r));
                    } catch (Exception e) {
                        System.out.println("Ошибка: " + e.getMessage());
                    }
                }
            }
        }
    }
}
