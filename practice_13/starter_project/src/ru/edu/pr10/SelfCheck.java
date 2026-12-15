package ru.edu.pr10;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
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

    private static String catchIae(Runnable r) {
        try {
            r.run();
            return null;
        } catch (IllegalArgumentException e) {
            return e.getMessage();
        }
    }

    private static void runUnitTests() {
        LocalDateTime now = LocalDateTime.of(2026, 10, 1, 8, 0);
        Booking demo = new Booking("B-01", "R1",
                LocalDateTime.of(2026, 10, 1, 10, 0),
                LocalDateTime.of(2026, 10, 1, 11, 0));
        System.out.println("DEMO Booking record: id=" + demo.id()
                + ", room=" + demo.roomId()
                + ", duration=" + demo.duration().toMinutes() + "m");

        check("T01 Booking duration > 0", demo.duration().toMinutes() == 60);
        check("T02 Booking accessors", "B-01".equals(demo.id()) && "R1".equals(demo.roomId()));

        BookingRepository repo3 = new BookingRepository();
        BookingService s3 = new BookingService(repo3);
        Booking bEx = new Booking("E1", "R1",
                LocalDateTime.of(2026, 10, 1, 10, 0),
                LocalDateTime.of(2026, 10, 1, 12, 0));
        check("T03 overlaps не пересекаются -> false",
                !s3.overlaps(bEx, LocalDateTime.of(2026, 10, 1, 13, 0), LocalDateTime.of(2026, 10, 1, 14, 0)));
        check("T04 overlaps частичное пересечение -> true",
                s3.overlaps(bEx, LocalDateTime.of(2026, 10, 1, 11, 0), LocalDateTime.of(2026, 10, 1, 13, 0)));
        check("T05 overlaps касание endA == startB -> false (R4)",
                !s3.overlaps(bEx, LocalDateTime.of(2026, 10, 1, 12, 0), LocalDateTime.of(2026, 10, 1, 13, 0)));
        check("T06 overlaps полное вложение -> true",
                s3.overlaps(bEx, LocalDateTime.of(2026, 10, 1, 10, 30), LocalDateTime.of(2026, 10, 1, 11, 30)));

        repo3.save(bEx);
        check("T07 isAvailable свободное время -> true",
                s3.isAvailable("R1", LocalDateTime.of(2026, 10, 1, 14, 0), LocalDateTime.of(2026, 10, 1, 15, 0)));
        check("T08 isAvailable занятое время -> false",
                !s3.isAvailable("R1", LocalDateTime.of(2026, 10, 1, 11, 0), LocalDateTime.of(2026, 10, 1, 11, 30)));
        check("T09 isAvailable не меняет репозиторий", repo3.findByRoom("R1").size() == 1);

        BookingRepository repo = new BookingRepository();
        BookingService service = new BookingService(repo);
        Booking b10 = service.book("B10", "R1",
                LocalDateTime.of(2026, 10, 1, 10, 0),
                LocalDateTime.of(2026, 10, 1, 11, 0), now);
        check("T10 book корректное бронирование", b10 != null && repo.findByRoom("R1").size() == 1);
        check("T11 book end <= start (R1) -> IAE",
                catchIae(() -> service.book("B11", "R1",
                        LocalDateTime.of(2026, 10, 1, 12, 0),
                        LocalDateTime.of(2026, 10, 1, 12, 0), now)) != null);
        check("T12 book длительность 14 мин (R2) -> IAE",
                catchIae(() -> service.book("B12", "R1",
                        LocalDateTime.of(2026, 10, 1, 12, 0),
                        LocalDateTime.of(2026, 10, 1, 12, 14), now)) != null);
        check("T13 book длительность 9 ч (R2) -> IAE",
                catchIae(() -> service.book("B13", "R1",
                        LocalDateTime.of(2026, 10, 1, 12, 0),
                        LocalDateTime.of(2026, 10, 1, 21, 0), now)) != null);

        Booking b14 = service.book("B14", "R2",
                LocalDateTime.of(2026, 10, 1, 10, 0),
                LocalDateTime.of(2026, 10, 1, 10, 15), now);
        check("T14 book ровно 15 мин (R2) -> успех", b14.duration().toMinutes() == 15);

        Booking b15 = service.book("B15", "R2",
                LocalDateTime.of(2026, 10, 1, 11, 0),
                LocalDateTime.of(2026, 10, 1, 19, 0), now);
        check("T15 book ровно 8 часов (R2) -> успех", b15.duration().toHours() == 8);

        check("T16 book start в прошлом (R5) -> IAE",
                catchIae(() -> service.book("B16", "R1",
                        LocalDateTime.of(2026, 10, 1, 7, 30),
                        LocalDateTime.of(2026, 10, 1, 8, 0), now)) != null);
        check("T17 book конфликт (R3) -> IAE",
                catchIae(() -> service.book("B17", "R1",
                        LocalDateTime.of(2026, 10, 1, 10, 30),
                        LocalDateTime.of(2026, 10, 1, 11, 30), now)) != null);

        // Тест 18 адаптирован под Вариант 9: касание 11:00 отклоняется из-за буфера 20 минут
        String touchMsg = catchIae(() -> service.book("B18", "R1",
                LocalDateTime.of(2026, 10, 1, 11, 0),
                LocalDateTime.of(2026, 10, 1, 12, 0), now));
        check("T18 [V9-A] Граничное касание 11:00 отклоняется буфером 20 мин ('R3: room is not available')",
                "R3: room is not available".equals(touchMsg));

        // 19-22: Вариант 9 (Часть А и Часть Б)
        BookingRepository bufRepo = new BookingRepository();
        BookingService bufSvc = new BookingService(bufRepo);
        bufSvc.book("BASE", "R9",
                LocalDateTime.of(2026, 10, 1, 11, 0),
                LocalDateTime.of(2026, 10, 1, 12, 0), now);

        String reject1215 = catchIae(() -> bufSvc.book("TOO-CLOSE", "R9",
                LocalDateTime.of(2026, 10, 1, 12, 15),
                LocalDateTime.of(2026, 10, 1, 13, 0), now));
        Booking allow1220 = bufSvc.book("OK-GAP", "R9",
                LocalDateTime.of(2026, 10, 1, 12, 20),
                LocalDateTime.of(2026, 10, 1, 13, 0), now);
        check("T19 [V9-A] Граничная пара буфера 20 мин: 12:15 (отказ) vs 12:20 (успех)",
                "R3: room is not available".equals(reject1215) && allow1220 != null);

        String rejectBefore = catchIae(() -> bufSvc.book("TOO-CLOSE-BEFORE", "R9",
                LocalDateTime.of(2026, 10, 1, 10, 0),
                LocalDateTime.of(2026, 10, 1, 10, 45), now));
        Booking allowOtherRoom = bufSvc.book("OTHER-ROOM", "R99",
                LocalDateTime.of(2026, 10, 1, 11, 0),
                LocalDateTime.of(2026, 10, 1, 12, 0), now);
        check("T20 [V9-A] Буфер действует до начала существующей брони и не мешает другой комнате",
                "R3: room is not available".equals(rejectBefore) && allowOtherRoom != null);

        // Загрузка R9 за 2026-10-01: 60 мин + 40 мин = 100 мин / 1440
        LocalDate targetDate = LocalDate.of(2026, 10, 1);
        double expectedUtil = 100.0 / 1440.0;
        check("T21 [V9-B] addUtilization вычисляет долю суток (100/1440) и 0.0 без броней",
                Math.abs(bufSvc.addUtilization("R9", targetDate) - expectedUtil) < 0.0001
                        && Math.abs(bufSvc.addUtilization("EMPTY-ROOM", targetDate) - 0.0) < 0.0001);

        // Переполнение > 1440 минут ограничивается 1.0
        BookingRepository fullRepo = new BookingRepository();
        BookingService fullSvc = new BookingService(fullRepo);
        fullRepo.save(new Booking("F1", "RX", LocalDateTime.of(2026, 10, 2, 0, 0), LocalDateTime.of(2026, 10, 2, 16, 0)));
        fullRepo.save(new Booking("F2", "RX", LocalDateTime.of(2026, 10, 2, 10, 0), LocalDateTime.of(2026, 10, 2, 22, 0)));
        check("T22 [V9-B] addUtilization ограничивается значением 1.0 при сумме > 1440 мин",
                Math.abs(fullSvc.addUtilization("RX", LocalDate.of(2026, 10, 2)) - 1.0) < 0.0001);
    }

    private static void runCsv(Path csv) {
        System.out.println("\n--- Data-driven check: " + csv + " ---");
        if (!Files.exists(csv)) return;
        BookingService service = new BookingService(new BookingRepository());
        LocalDateTime now = LocalDateTime.of(2026, 10, 1, 8, 0);
        int total = 0;
        int matched = 0;
        try {
            List<String> lines = Files.readAllLines(csv, StandardCharsets.UTF_8);
            for (int i = 1; i < lines.size(); i++) {
                String line = lines.get(i).trim();
                if (line.isEmpty()) continue;
                total++;
                String[] p = line.split(";", -1);
                String expected = p[3].trim();
                String actual;
                try {
                    service.book("CSV-" + i, p[0].trim(),
                            LocalDateTime.parse(p[1].trim()),
                            LocalDateTime.parse(p[2].trim()), now);
                    actual = "OK";
                } catch (IllegalArgumentException e) {
                    actual = "ERROR";
                }
                if (actual.equals(expected)) matched++;
                System.out.println("Row " + i + ": " + p[0] + " [" + p[1] + ".." + p[2] + "] -> " + actual);
            }
            System.out.println("CSV Summary: " + matched + " / " + total + " MATCH");
            System.out.printf(Locale.US, "Utilization R1 on 2026-10-01 = %.4f%n",
                    service.addUtilization("R1", LocalDate.of(2026, 10, 1)));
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
                BookingService service = new BookingService(new BookingRepository());
                LocalDateTime now = LocalDateTime.of(2026, 10, 1, 8, 0);
                Scanner sc = new Scanner(System.in, StandardCharsets.UTF_8);
                System.out.println("\nИнтерактивный режим (room;startISO;endISO) или 'exit':");
                while (sc.hasNextLine()) {
                    String s = sc.nextLine().trim();
                    if (s.isEmpty() || "exit".equalsIgnoreCase(s)) break;
                    String[] p = s.split(";", -1);
                    if (p.length != 3) continue;
                    try {
                        Booking b = service.book("INT", p[0].trim(), LocalDateTime.parse(p[1].trim()),
                                LocalDateTime.parse(p[2].trim()), now);
                        System.out.println("OK: " + b);
                    } catch (Exception e) {
                        System.out.println("Ошибка: " + e.getMessage());
                    }
                }
            }
        }
    }
}
