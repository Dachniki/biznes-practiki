package ru.edu.pr12;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class SelfCheck {
    private static int passed = 0;
    private static int failed = 0;

    // Вариант 9 (Часть Б): подсчёт успешных уведомлений с приоритетом HIGH
    public static int addHighPriorityCount(NotificationResult r) {
        if (r != null && r.success() && r.details() != null && r.details().contains("[priority=HIGH]")) {
            return 1;
        }
        return 0;
    }

    private static void check(String name, boolean ok) {
        if (ok) {
            passed++;
            System.out.println("[PASS] " + name);
        } else {
            failed++;
            System.out.println("[FAIL] " + name);
        }
    }

    private static void runUnitTests() {
        ChannelFactory factory = new ChannelFactory();
        NotificationService service = new NotificationService(factory);

        NotificationRequest demo = new NotificationRequest(
                ChannelType.EMAIL, "user@example.com", "hello", Priority.NORMAL);
        System.out.println("DEMO NotificationRequest: type=" + demo.type()
                + ", recipient=" + demo.recipient()
                + ", message=" + demo.message()
                + ", priority=" + demo.priority());

        check("T01 NotificationRequest accessors",
                demo.type() == ChannelType.EMAIL && demo.priority() == Priority.NORMAL);

        EmailChannel email = new EmailChannel();
        check("T02 EmailChannel.supports valid",
                email.supports(new NotificationRequest(ChannelType.EMAIL, "user@example.com", "hi", Priority.LOW)));
        check("T03 EmailChannel.supports without '@'",
                !email.supports(new NotificationRequest(ChannelType.EMAIL, "user", "hi", Priority.LOW)));
        check("T04 EmailChannel.send success",
                email.send(new NotificationRequest(ChannelType.EMAIL, "user@example.com", "hi", Priority.LOW)).success());

        SmsChannel sms = new SmsChannel();
        check("T05 SmsChannel.supports valid",
                sms.supports(new NotificationRequest(ChannelType.SMS, "+79990000000", "code", Priority.NORMAL)));
        check("T06 SmsChannel.supports without '+'",
                !sms.supports(new NotificationRequest(ChannelType.SMS, "89990000000", "code", Priority.NORMAL)));
        check("T07 SmsChannel.send success",
                sms.send(new NotificationRequest(ChannelType.SMS, "+79990000000", "code", Priority.NORMAL)).success());

        InternalChannel internal = new InternalChannel();
        check("T08 InternalChannel.supports valid",
                internal.supports(new NotificationRequest(ChannelType.INTERNAL, "u-100", "ping", Priority.LOW)));
        check("T09 InternalChannel.supports empty -> false",
                !internal.supports(new NotificationRequest(ChannelType.INTERNAL, "", "ping", Priority.LOW)));

        check("T10 ChannelFactory.get(EMAIL)", factory.get(ChannelType.EMAIL) instanceof EmailChannel);
        check("T11 ChannelFactory.get(SMS)", factory.get(ChannelType.SMS) instanceof SmsChannel);
        check("T12 ChannelFactory.get(INTERNAL)", factory.get(ChannelType.INTERNAL) instanceof InternalChannel);

        NotificationResult r13 = service.notify(new NotificationRequest(ChannelType.EMAIL, "a@b.ru", "hi", Priority.NORMAL));
        check("T13 NotificationService.notify valid EMAIL", r13.success());
        NotificationResult r14 = service.notify(new NotificationRequest(ChannelType.SMS, "12345", "hi", Priority.LOW));
        check("T14 NotificationService.notify invalid SMS -> invalid recipient",
                !r14.success() && "invalid recipient".equals(r14.details()));
        NotificationResult r15 = service.notify(new NotificationRequest(ChannelType.INTERNAL, "", "hi", Priority.NORMAL));
        check("T15 NotificationService.notify empty INTERNAL -> false", !r15.success());
        check("T16 NotificationService.notify type=null -> error",
                !service.notify(new NotificationRequest(null, "a@b.ru", "hi", Priority.LOW)).success());
        check("T17 NotificationService.notify empty message -> error",
                !service.notify(new NotificationRequest(ChannelType.EMAIL, "a@b.ru", "", Priority.NORMAL)).success());

        final Map<ChannelType, NotificationChannel> stubs = new HashMap<>();
        stubs.put(ChannelType.EMAIL, new NotificationChannel() {
            @Override public boolean supports(NotificationRequest r) { return true; }
            @Override public NotificationResult send(NotificationRequest r) { return new NotificationResult(true, "FAKE"); }
        });
        NotificationService stubSvc = new NotificationService(new ChannelFactory() {
            @Override public NotificationChannel get(ChannelType t) { return stubs.get(t); }
        });
        NotificationResult r18 = stubSvc.notify(new NotificationRequest(ChannelType.EMAIL, "x", "m", Priority.LOW));
        check("T18 DI with fake ChannelFactory", r18.success() && r18.details().startsWith("FAKE"));

        // 19-22: Вариант 9 (Часть А и Часть Б)
        NotificationResult pLow = service.notify(new NotificationRequest(ChannelType.EMAIL, "u@r.ru", "m1", Priority.LOW));
        NotificationResult pNorm = service.notify(new NotificationRequest(ChannelType.SMS, "+79991112233", "m2", Priority.NORMAL));
        NotificationResult pHigh = service.notify(new NotificationRequest(ChannelType.INTERNAL, "u-1", "m3", Priority.HIGH));
        check("T19 [V9-A] Все три приоритета LOW, NORMAL, HIGH успешно доставляются без влияния на R1",
                pLow.success() && pNorm.success() && pHigh.success());

        NotificationResult pNull = service.notify(new NotificationRequest(ChannelType.EMAIL, "u@r.ru", "m", null));
        NotificationResult badHigh = service.notify(new NotificationRequest(ChannelType.EMAIL, "bad", "m", Priority.HIGH));
        check("T20 [V9-A] priority=null отклоняется, невалидный адресат при HIGH тоже отклоняется",
                !pNull.success() && !badHigh.success());

        NotificationResult pHigh2 = service.notify(new NotificationRequest(ChannelType.EMAIL, "boss@r.ru", "alert", Priority.HIGH));
        List<NotificationResult> batch = List.of(pLow, pNorm, pHigh, pHigh2, badHigh);
        int highCount = 0;
        for (NotificationResult item : batch) {
            highCount += addHighPriorityCount(item);
        }
        check("T21 [V9-B] addHighPriorityCount в смешанной партии == 2", highCount == 2);

        List<NotificationResult> baseBatch = List.of(r13, r14, r15, pLow, pNorm);
        int baseHighCount = 0;
        for (NotificationResult item : baseBatch) {
            baseHighCount += addHighPriorityCount(item);
        }
        check("T22 [V9-B] addHighPriorityCount для базовых LOW/NORMAL == 0", baseHighCount == 0);
    }

    private static void runCsv(Path csv) {
        System.out.println("\n--- Data-driven check: " + csv + " ---");
        if (!Files.exists(csv)) return;
        NotificationService service = new NotificationService(new ChannelFactory());
        int total = 0, ok = 0, err = 0, highCnt = 0;
        try {
            List<String> lines = Files.readAllLines(csv, StandardCharsets.UTF_8);
            for (int i = 1; i < lines.size(); i++) {
                String line = lines.get(i);
                if (line.isBlank()) continue;
                total++;
                String[] p = line.split(";", -1);
                ChannelType type = ChannelType.valueOf(p[0].trim());
                String rec = p[1];
                String msg = p[2];
                Priority prio = p.length > 3 && !p[3].isBlank() ? Priority.valueOf(p[3].trim()) : Priority.NORMAL;
                NotificationResult res = service.notify(new NotificationRequest(type, rec, msg, prio));
                if (res.success()) ok++; else err++;
                highCnt += addHighPriorityCount(res);
                System.out.println("Row " + i + ": " + type + " (" + prio + ") -> success=" + res.success() + " (" + res.details() + ")");
            }
            System.out.println("CSV Summary: total=" + total + ", success=" + ok + ", failed=" + err + ", highSent=" + highCnt);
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
                NotificationService svc = new NotificationService(new ChannelFactory());
                Scanner sc = new Scanner(System.in, StandardCharsets.UTF_8);
                System.out.println("\nИнтерактивный режим (TYPE;recipient;message;PRIORITY) или 'exit':");
                while (sc.hasNextLine()) {
                    String s = sc.nextLine().trim();
                    if (s.isEmpty() || "exit".equalsIgnoreCase(s)) break;
                    String[] p = s.split(";", -1);
                    if (p.length < 4) continue;
                    try {
                        NotificationResult res = svc.notify(new NotificationRequest(
                                ChannelType.valueOf(p[0].trim().toUpperCase()), p[1], p[2],
                                Priority.valueOf(p[3].trim().toUpperCase())));
                        System.out.println("Результат: " + res);
                    } catch (Exception e) {
                        System.out.println("Ошибка: " + e.getMessage());
                    }
                }
            }
        }
    }
}
