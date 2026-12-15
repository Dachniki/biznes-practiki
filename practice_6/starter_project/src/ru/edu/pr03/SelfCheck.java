package ru.edu.pr03;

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

    private static void runUnitTests() {
        ApprovalRouter router = new ApprovalRouter();
        ApprovalRoute demo = router.route(10_000L, true, RiskLevel.LOW, false);
        System.out.println("DEMO route(10000, true, LOW, false) = " + demo);

        check("T01 ПД + HIGH + urgent -> SECURITY_REVIEW (R1)",
                router.route(1_000_000, true, RiskLevel.HIGH, true) == ApprovalRoute.SECURITY_REVIEW);
        // Тест 2 адаптирован под Вариант 9: urgent && HIGH (без ПД) -> URGENT_DIRECTOR
        check("T02 [V9-A] urgent=true + HIGH (без ПД) -> URGENT_DIRECTOR",
                router.route(10_000, true, RiskLevel.HIGH, false) == ApprovalRoute.URGENT_DIRECTOR);
        check("T03 MEDIUM + 500_000 + urgent -> FINANCE_REVIEW",
                router.route(500_000, true, RiskLevel.MEDIUM, false) == ApprovalRoute.FINANCE_REVIEW);
        check("T04 LOW + 499_999 + urgent -> FAST_TRACK",
                router.route(499_999, true, RiskLevel.LOW, false) == ApprovalRoute.FAST_TRACK);

        check("T05 Базовый SECURITY_REVIEW",
                router.route(10_000, false, RiskLevel.LOW, true) == ApprovalRoute.SECURITY_REVIEW);
        check("T06 Базовый DIRECTOR_REVIEW (urgent=false, HIGH)",
                router.route(10_000, false, RiskLevel.HIGH, false) == ApprovalRoute.DIRECTOR_REVIEW);
        check("T07 Базовый FINANCE_REVIEW",
                router.route(600_000, false, RiskLevel.MEDIUM, false) == ApprovalRoute.FINANCE_REVIEW);
        check("T08 Базовый FAST_TRACK", demo == ApprovalRoute.FAST_TRACK);
        check("T09 Базовый STANDARD",
                router.route(10_000, false, RiskLevel.MEDIUM, false) == ApprovalRoute.STANDARD);

        check("T10 Граница 499_999 -> STANDARD",
                router.route(499_999, false, RiskLevel.LOW, false) == ApprovalRoute.STANDARD);
        check("T11 Граница 500_000 -> FINANCE_REVIEW",
                router.route(500_000, false, RiskLevel.LOW, false) == ApprovalRoute.FINANCE_REVIEW);
        check("T12 Граница 0 -> STANDARD",
                router.route(0, false, RiskLevel.LOW, false) == ApprovalRoute.STANDARD);

        boolean negThrew = false;
        try { router.route(-1, false, RiskLevel.LOW, false); } catch (IllegalArgumentException e) { negThrew = true; }
        check("T13 Отрицательная сумма -> IAE", negThrew);

        boolean nullRiskThrew = false;
        try { router.route(10_000, false, null, false); } catch (IllegalArgumentException e) { nullRiskThrew = true; }
        check("T14 risk=null -> IAE", nullRiskThrew);

        // 15-18: Вариант 9 (Часть А и Часть Б)
        check("T15 [V9-A] 600_000 + urgent + HIGH (без ПД) -> URGENT_DIRECTOR (выше FINANCE_REVIEW)",
                router.route(600_000, true, RiskLevel.HIGH, false) == ApprovalRoute.URGENT_DIRECTOR);
        check("T16 [V9-A] 600_000 + urgent=false + HIGH -> DIRECTOR_REVIEW (urgent обязателен)",
                router.route(600_000, false, RiskLevel.HIGH, false) == ApprovalRoute.DIRECTOR_REVIEW);
        check("T17 [V9-B] addUrgentDirectorFlag(true, HIGH) == true",
                router.addUrgentDirectorFlag(true, RiskLevel.HIGH));
        check("T18 [V9-B] addUrgentDirectorFlag возвращает false для остальных комбинаций",
                !router.addUrgentDirectorFlag(false, RiskLevel.HIGH)
                        && !router.addUrgentDirectorFlag(true, RiskLevel.MEDIUM)
                        && !router.addUrgentDirectorFlag(true, RiskLevel.LOW)
                        && !router.addUrgentDirectorFlag(true, null));
    }

    private static void runCsv(ApprovalRouter router, Path csv) {
        System.out.println("\n--- Data-driven check: " + csv + " ---");
        if (!Files.exists(csv)) return;
        int total = 0, matched = 0;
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
                    long amt = Long.parseLong(p[0].trim());
                    boolean urg = Boolean.parseBoolean(p[1].trim());
                    RiskLevel risk = "null".equalsIgnoreCase(p[2].trim()) ? null
                            : RiskLevel.valueOf(p[2].trim().toUpperCase(Locale.ROOT));
                    boolean pd = Boolean.parseBoolean(p[3].trim());
                    actual = router.route(amt, urg, risk, pd).name();
                } catch (Exception e) {
                    actual = "ERROR";
                }
                if (actual.equals(expected)) matched++;
                System.out.println("Row " + i + ": " + line + " -> " + actual);
            }
            System.out.println("CSV Summary: " + matched + " / " + total + " MATCH");
        } catch (Exception e) {
            System.out.println("CSV Error: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        runUnitTests();
        System.out.println("\nUNIT TESTS SUMMARY: " + passed + " / " + (passed + failed) + " PASS");
        if (failed > 0) System.exit(1);

        ApprovalRouter router = new ApprovalRouter();
        Path csv = Path.of("data", "sample.csv");
        if (!Files.exists(csv)) csv = Path.of("..", "data", "sample.csv");
        runCsv(router, csv);

        for (String arg : args) {
            if ("--interactive".equals(arg)) {
                Scanner sc = new Scanner(System.in, StandardCharsets.UTF_8);
                System.out.println("\nИнтерактивный режим (amount;urgent;risk;personal) или 'exit':");
                while (sc.hasNextLine()) {
                    String s = sc.nextLine().trim();
                    if (s.isEmpty() || "exit".equalsIgnoreCase(s)) break;
                    String[] p = s.split(";", -1);
                    if (p.length != 4) continue;
                    try {
                        System.out.println("Маршрут: " + router.route(Long.parseLong(p[0].trim()),
                                Boolean.parseBoolean(p[1].trim()), RiskLevel.valueOf(p[2].trim().toUpperCase()),
                                Boolean.parseBoolean(p[3].trim())));
                    } catch (Exception e) {
                        System.out.println("Ошибка: " + e.getMessage());
                    }
                }
            }
        }
    }
}
