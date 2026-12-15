package ru.edu.pr05;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

public class SelfCheck {
    private static int passed = 0;
    private static int failed = 0;

    private static void check(String name, boolean ok) {
        if (ok) { passed++; System.out.println("[PASS] " + name); }
        else { failed++; System.out.println("[FAIL] " + name); }
    }

    private static boolean throwsIAE(Runnable r) {
        try { r.run(); return false; } catch (IllegalArgumentException e) { return true; }
    }

    private static boolean throwsISE(Runnable r) {
        try { r.run(); return false; } catch (IllegalStateException e) { return true; }
    }

    private static void runUnitTests() {
        LocalDate d1 = LocalDate.of(2026, 10, 10);
        LocalDate d2 = LocalDate.of(2026, 10, 12);

        BusinessTrip demo = new BusinessTrip("T-01", d1, d2);
        System.out.println("DEMO BusinessTrip: id=" + demo.getId() + ", status=" + demo.getStatus());

        check("T01 Создание заявки -> DRAFT", demo.getStatus() == TripStatus.DRAFT);
        check("T02 id=null -> IAE", throwsIAE(() -> new BusinessTrip(null, d1, d2)));
        check("T03 id='' -> IAE", throwsIAE(() -> new BusinessTrip("", d1, d2)));
        check("T04 start=null -> IAE", throwsIAE(() -> new BusinessTrip("T", null, d2)));
        check("T05 start > end -> IAE", throwsIAE(() -> new BusinessTrip("T", d2, d1)));

        BusinessTrip t6 = new BusinessTrip("T6", d1, d2);
        t6.submit();
        check("T06 submit из DRAFT -> SUBMITTED", t6.getStatus() == TripStatus.SUBMITTED);
        check("T07 Повторный submit -> ISE", throwsISE(t6::submit));

        // Тест 8 адаптирован под Вариант 9: approve в тот же день отклоняется; через 1 день -> APPROVED
        check("T08 [V9-A] approve в день submit -> ISE, через >= 1 день -> APPROVED",
                throwsISE(t6::approve) && checkApproveNextDay());

        check("T09 approve из DRAFT -> ISE", throwsISE(() -> new BusinessTrip("T9", d1, d2).approve()));

        BusinessTrip t10 = new BusinessTrip("T10", d1, d2);
        t10.submit();
        t10.reject("Превышен лимит командировки");
        check("T10 reject с причиной >= 10 символов -> REJECTED", t10.getStatus() == TripStatus.REJECTED);

        BusinessTrip t11 = new BusinessTrip("T11", d1, d2);
        t11.submit();
        check("T11 reject причина 3 символа -> IAE", throwsIAE(() -> t11.reject("нет")));
        check("T12 reject из DRAFT -> ISE", throwsISE(() -> new BusinessTrip("T12", d1, d2).reject("Причина достаточно длинная")));

        BusinessTrip t13 = new BusinessTrip("T13", d1, d2);
        t13.cancel();
        check("T13 cancel из DRAFT -> CANCELLED", t13.getStatus() == TripStatus.CANCELLED);

        BusinessTrip t14 = new BusinessTrip("T14", d1, d2);
        t14.submit(LocalDate.now().minusDays(2));
        t14.approve(LocalDate.now());
        t14.complete(d2);
        check("T14 cancel из COMPLETED -> ISE", throwsISE(t14::cancel));
        check("T15 complete из APPROVED при today >= end -> COMPLETED", t14.getStatus() == TripStatus.COMPLETED);

        BusinessTrip t16 = new BusinessTrip("T16", d1, d2);
        t16.submit();
        check("T16 complete из SUBMITTED -> ISE", throwsISE(() -> t16.complete(d2)));

        BusinessTrip t17 = new BusinessTrip("T17", d1, d2);
        t17.submit(LocalDate.now().minusDays(2));
        t17.approve(LocalDate.now());
        check("T17 complete до end -> ISE", throwsISE(() -> t17.complete(d2.minusDays(1))));
        check("T18 getRejectionReason сохранена", "Превышен лимит командировки".equals(t10.getRejectionReason()));

        // 19-22: Вариант 9 (Часть А и Часть Б)
        BusinessTrip sameDay = new BusinessTrip("V9-SAME", d1, d2);
        sameDay.submit(LocalDate.of(2026, 12, 1));
        check("T19 [V9-A] approve в тот же день (0 дней в SUBMITTED) -> IllegalStateException",
                throwsISE(() -> sameDay.approve(LocalDate.of(2026, 12, 1))));

        sameDay.approve(LocalDate.of(2026, 12, 2));
        check("T20 [V9-A] approve ровно через 1 день после submit -> APPROVED",
                sameDay.getStatus() == TripStatus.APPROVED);

        BusinessTripService service = new BusinessTripService();
        BusinessTrip draftTrip = service.create("V9-DATE", d1, d2);
        LocalDate beforeSubmit = service.addSubmittedDate(draftTrip);
        draftTrip.submit();
        LocalDate afterSubmit = service.addSubmittedDate(draftTrip);
        check("T21 [V9-B] addSubmittedDate: null до submit, LocalDate.now() после submit",
                beforeSubmit == null && LocalDate.now().equals(afterSubmit));

        check("T22 [V9-B] addSubmittedDate(null) -> IAE", throwsIAE(() -> service.addSubmittedDate(null)));
    }

    private static boolean checkApproveNextDay() {
        BusinessTrip t = new BusinessTrip("T8", LocalDate.of(2026, 10, 10), LocalDate.of(2026, 10, 12));
        t.submit(LocalDate.now().minusDays(1));
        t.approve(LocalDate.now());
        return t.getStatus() == TripStatus.APPROVED;
    }

    private static void runCsv(Path csv) {
        System.out.println("\n--- Data-driven check: " + csv + " ---");
        if (!Files.exists(csv)) return;
        int total = 0, matched = 0;
        try {
            List<String> lines = Files.readAllLines(csv, StandardCharsets.UTF_8);
            for (int i = 1; i < lines.size(); i++) {
                String line = lines.get(i).trim();
                if (line.isEmpty() || line.startsWith("#")) continue;
                total++;
                String[] p = line.split(";", -1);
                String expected = p[4].trim();
                String actual;
                try {
                    BusinessTrip trip = new BusinessTrip(p[0].trim(), LocalDate.parse(p[1].trim()), LocalDate.parse(p[2].trim()));
                    switch (p[3].trim().toUpperCase()) {
                        case "SUBMIT" -> trip.submit();
                        case "APPROVE" -> { trip.submit(); trip.approve(); }
                        case "APPROVE_NEXT_DAY" -> { trip.submit(LocalDate.now().minusDays(1)); trip.approve(); }
                        case "REJECT" -> trip.reject("Причина длиннее десяти");
                        case "CANCEL" -> trip.cancel();
                        case "COMPLETE" -> trip.complete();
                        default -> throw new IllegalArgumentException("unknown action");
                    }
                    actual = "OK:status=" + trip.getStatus();
                } catch (IllegalStateException e) {
                    actual = "ERROR:IllegalStateException";
                } catch (IllegalArgumentException e) {
                    actual = "SKIP:" + e.getMessage();
                }
                if (actual.equals(expected) || (expected.startsWith("SKIP:") && actual.startsWith("SKIP:"))) matched++;
                System.out.println("Row " + i + ": " + p[0] + " " + p[3] + " -> " + actual);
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

        Path csv = Path.of("data", "sample.csv");
        if (!Files.exists(csv)) csv = Path.of("..", "data", "sample.csv");
        runCsv(csv);

        for (String arg : args) {
            if ("--interactive".equals(arg)) {
                BusinessTripService svc = new BusinessTripService();
                Scanner sc = new Scanner(System.in, StandardCharsets.UTF_8);
                System.out.println("\nИнтерактивный режим (id;start;end;action) или 'exit':");
                while (sc.hasNextLine()) {
                    String s = sc.nextLine().trim();
                    if (s.isEmpty() || "exit".equalsIgnoreCase(s)) break;
                    String[] p = s.split(";", -1);
                    if (p.length < 4) continue;
                    try {
                        BusinessTrip t = svc.create(p[0].trim(), LocalDate.parse(p[1].trim()), LocalDate.parse(p[2].trim()));
                        if ("SUBMIT".equalsIgnoreCase(p[3].trim())) t.submit();
                        else if ("APPROVE".equalsIgnoreCase(p[3].trim())) { t.submit(); t.approve(); }
                        System.out.println("Статус=" + t.getStatus() + ", submittedDate=" + svc.addSubmittedDate(t));
                    } catch (Exception e) {
                        System.out.println("Ошибка: " + e.getMessage());
                    }
                }
            }
        }
    }
}
