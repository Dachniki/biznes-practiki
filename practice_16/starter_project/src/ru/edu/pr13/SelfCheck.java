package ru.edu.pr13;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Scanner;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.CountDownLatch;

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

    private static void runUnitTests() throws InterruptedException {
        DocumentProcessor docProc = new DocumentProcessor();
        BatchProcessor batchProc = new BatchProcessor(docProc);

        Document demo = new Document("D1", 120, "PDF");
        System.out.println("DEMO Document: id=" + demo.id() + ", sizeKb=" + demo.sizeKb() + ", type=" + demo.type());

        check("T01 Document record", "D1".equals(demo.id()) && demo.sizeKb() == 120);
        check("T02 DocumentProcessor.process", docProc.process(demo).checksum() == ((long) "D1".hashCode() * 31 + 120));

        boolean threwNeg = false;
        try { docProc.process(new Document("NEG", -1, "PDF")); } catch (IllegalArgumentException e) { threwNeg = true; }
        check("T03 DocumentProcessor sizeKb=-1 -> IAE", threwNeg);

        BatchResult b4 = new BatchResult();
        b4.registerSuccess(); b4.registerSuccess(); b4.registerSuccess();
        check("T04 BatchResult.registerSuccess x3 == 3", b4.successCount() == 3);

        BatchResult b5 = new BatchResult();
        b5.registerError("D1", "e1"); b5.registerError("D2", "e2");
        check("T05 BatchResult.registerError x2 == 2", b5.errors().size() == 2);

        final BatchResult b6 = new BatchResult();
        CountDownLatch latch = new CountDownLatch(4);
        for (int i = 0; i < 4; i++) {
            new Thread(() -> { b6.registerSuccess(); latch.countDown(); }).start();
        }
        latch.await();
        check("T06 Concurrent registerSuccess x4 == 4", b6.successCount() == 4);

        BatchResult r7 = batchProc.processAll(List.of(demo), 0);
        check("T07 poolSize=0 -> 1", r7.appliedPoolSize() == 1 && r7.successCount() == 1);

        BatchResult r8 = batchProc.processAll(List.of(demo), 20);
        check("T08 poolSize=20 -> 8", r8.appliedPoolSize() == 8 && r8.successCount() == 1);

        BatchResult r9 = batchProc.processAll(Collections.emptyList(), 2);
        check("T09 Empty list -> empty BatchResult", r9.successCount() == 0 && r9.errors().isEmpty());

        check("T10 1 doc -> success=1", batchProc.processAll(List.of(demo), 2).successCount() == 1);

        List<Document> four = List.of(
                new Document("D1", 10, "PDF"), new Document("D2", 20, "DOCX"),
                new Document("D3", 30, "TXT"), new Document("D4", 40, "PDF"));
        check("T11 4 docs, pool=2 -> success=4", batchProc.processAll(four, 2).successCount() == 4);

        BatchResult r12 = batchProc.processAll(List.of(
                new Document("OK1", 10, "PDF"), new Document("BAD", -1, "PDF"), new Document("OK2", 20, "TXT")), 2);
        check("T12 Isolated error for sizeKb=-1 (R2)", r12.successCount() == 2 && r12.errors().containsKey("BAD"));

        check("T13 isShutdown == true (R5)", batchProc.isLastExecutorShutdown());

        BatchResult r14 = batchProc.processAll(List.of(new Document(null, 10, "PDF"), new Document("OK", 20, "PDF")), 2);
        check("T14 id=null -> controlled error", r14.successCount() == 1 && r14.errors().size() == 1);

        List<Document> hundred = new ArrayList<>();
        for (int i = 1; i <= 100; i++) hundred.add(new Document("D-" + i, i, i % 2 == 0 ? "PDF" : "TXT"));
        BatchResult r15 = batchProc.processAll(hundred, 8);
        check("T15 100 docs, pool=8 -> success=100 (R4)", r15.successCount() == 100);

        check("T16 type=PDF processed", batchProc.processAll(List.of(new Document("P", 10, "PDF")), 2).successCount() == 1);
        check("T17 type=UNKNOWN processed", batchProc.processAll(List.of(new Document("U", 10, "UNKNOWN")), 2).successCount() == 1);

        BatchResult r18a = batchProc.processAll(List.of(demo), 2);
        BatchResult r18b = batchProc.processAll(four, 2);
        check("T18 Repeated processAll creates new BatchResult", r18a.successCount() == 1 && r18b.successCount() == 4 && r18a != r18b);

        // Тесты Варианта 9 (Часть А и Часть Б)
        check("T19 [V9-A] Пустая партия даёт пустую карту типов",
                BatchResult.addTypeCount(r9).isEmpty());

        BatchResult allTypes = batchProc.processAll(List.of(
                new Document("T1", 10, "PDF"),
                new Document("T2", 20, "DOCX"),
                new Document("T3", 30, "TXT"),
                new Document("T4", 40, "UNKNOWN"),
                new Document("FAIL", -5, "DOCX")
        ), 3);
        ConcurrentMap<String, Integer> allMap = BatchResult.addTypeCount(allTypes);
        check("T20 [V9-A] Учитываются все допустимые типы; ошибочные не попадают в карту типов",
                allMap.get("PDF") == 1 && allMap.get("DOCX") == 1 && allMap.get("TXT") == 1 && allMap.get("UNKNOWN") == 1);

        BatchResult specBatch = batchProc.processAll(List.of(
                new Document("P1", 100, "PDF"),
                new Document("P2", 200, "PDF"),
                new Document("T1", 50, "TXT")
        ), 2);
        ConcurrentMap<String, Integer> specMap = BatchResult.addTypeCount(specBatch);
        check("T21 [V9-B] addTypeCount для 2 PDF и 1 TXT -> {PDF=2, TXT=1}",
                specMap.size() == 2 && specMap.get("PDF") == 2 && specMap.get("TXT") == 1);

        ConcurrentMap<String, Integer> m100 = BatchResult.addTypeCount(r15);
        int sumTypes = 0;
        for (int v : m100.values()) sumTypes += v;
        check("T22 [V9-B] Сумма addTypeCount на 100 документах согласована с successCount (100)",
                sumTypes == r15.successCount() && m100.get("PDF") == 50 && m100.get("TXT") == 50);
    }

    private static void runCsv(Path csv) {
        System.out.println("\n--- Data-driven check: " + csv + " ---");
        if (!Files.exists(csv)) return;
        List<Document> docs = new ArrayList<>();
        try {
            List<String> lines = Files.readAllLines(csv, StandardCharsets.UTF_8);
            for (int i = 1; i < lines.size(); i++) {
                String line = lines.get(i).trim();
                if (line.isEmpty()) continue;
                String[] p = line.split(";", -1);
                docs.add(new Document(p[0].trim(), Integer.parseInt(p[1].trim()), p.length > 2 ? p[2].trim() : ""));
            }
        } catch (Exception e) {
            System.out.println("CSV error: " + e.getMessage());
            return;
        }
        BatchResult res = new BatchProcessor(new DocumentProcessor()).processAll(docs, 4);
        System.out.println("CSV Summary: total=" + docs.size()
                + ", success=" + res.successCount()
                + ", errors=" + res.errors().size()
                + ", typeCounts=" + BatchResult.addTypeCount(res));
        System.out.println("Errors: " + res.errors());
    }

    public static void main(String[] args) throws InterruptedException {
        runUnitTests();
        System.out.println("\nUNIT TESTS SUMMARY: " + passed + " / " + (passed + failed) + " PASS");
        if (failed > 0) System.exit(1);

        Path csv = Path.of("data", "sample.csv");
        if (!Files.exists(csv)) csv = Path.of("..", "data", "sample.csv");
        runCsv(csv);

        for (String arg : args) {
            if ("--interactive".equals(arg)) {
                BatchProcessor bp = new BatchProcessor(new DocumentProcessor());
                List<Document> docs = new ArrayList<>();
                Scanner sc = new Scanner(System.in, StandardCharsets.UTF_8);
                System.out.println("\nИнтерактивный режим (id;sizeKb;type), затем 'run <pool>' или 'exit':");
                while (sc.hasNextLine()) {
                    String s = sc.nextLine().trim();
                    if ("exit".equalsIgnoreCase(s)) break;
                    if (s.startsWith("run")) {
                        BatchResult r = bp.processAll(docs, 4);
                        System.out.println("success=" + r.successCount() + ", types=" + BatchResult.addTypeCount(r));
                        docs.clear();
                        continue;
                    }
                    String[] p = s.split(";", -1);
                    if (p.length >= 3) docs.add(new Document(p[0].trim(), Integer.parseInt(p[1].trim()), p[2].trim()));
                }
            }
        }
    }
}
