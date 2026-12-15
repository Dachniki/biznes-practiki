package ru.edu.pr06;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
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

    private static void runUnitTests() {
        StockItem nb = new StockItem("NB-01", "Notebook", Category.COMPUTER, 12);
        System.out.println("DEMO StockItem: " + nb);

        check("T01 StockItem valid", nb.getQuantity() == 12);
        check("T02 StockItem quantity=-1 -> IAE", throwsIAE(() -> new StockItem("X", "Bad", Category.COMPUTER, -1)));
        nb.increase(5);
        check("T03 StockItem.increase(5) -> 17", nb.getQuantity() == 17);
        check("T04 StockItem.increase(0) -> IAE", throwsIAE(() -> nb.increase(0)));
        nb.decrease(5);
        check("T05 StockItem.decrease(5) -> 12", nb.getQuantity() == 12);
        check("T06 StockItem.decrease(13) -> IAE", throwsIAE(() -> nb.decrease(13)));

        Warehouse wh = new Warehouse();
        wh.addItem(new StockItem("NB-01", "Notebook", Category.COMPUTER, 12));
        check("T07 Warehouse.addItem -> count=1", wh.itemsCount() == 1);
        check("T08 Warehouse.addItem duplicate code -> IAE (R1)",
                throwsIAE(() -> wh.addItem(new StockItem("NB-01", "Dup", Category.COMPUTER, 5))));
        check("T09 Warehouse.addItem(null) -> IAE", throwsIAE(() -> wh.addItem(null)));

        wh.receive("NB-01", 5);
        check("T10 receive(NB-01, 5) -> qty=17, movements=1",
                wh.getItem("NB-01").getQuantity() == 17 && wh.movementsCount() == 1);
        check("T11 receive nonexistent -> IAE", throwsIAE(() -> wh.receive("XX-99", 5)));

        wh.issue("NB-01", 3);
        check("T12 issue(NB-01, 3) -> qty=14, movements=2",
                wh.getItem("NB-01").getQuantity() == 14 && wh.movementsCount() == 2);
        check("T13 issue > balance -> IAE", throwsIAE(() -> wh.issue("NB-01", 100)));
        check("T14 issue nonexistent -> IAE", throwsIAE(() -> wh.issue("XX-99", 3)));

        wh.addItem(new StockItem("PC-01", "PC", Category.COMPUTER, 6));
        wh.addItem(new StockItem("MN-01", "Monitor", Category.DISPLAY, 7));
        wh.addItem(new StockItem("KB-01", "Keyboard", Category.PERIPHERAL, 20));

        List<StockItem> comps = wh.findByCategory(Category.COMPUTER);
        check("T15 findByCategory(COMPUTER) -> 2", comps.size() == 2);
        check("T16 findByCategory(NETWORK) -> empty", wh.findByCategory(Category.NETWORK).isEmpty());
        comps.clear();
        check("T17 findByCategory returns safe copy (R5)", wh.findByCategory(Category.COMPUTER).size() == 2);

        Map<Category, Integer> totals = wh.totalsByCategory();
        check("T18 totalsByCategory",
                totals.get(Category.COMPUTER) == 20 && totals.get(Category.DISPLAY) == 7 && totals.get(Category.PERIPHERAL) == 20);

        // 19-22: Вариант 9 (Часть А и Часть Б)
        int beforeZeroOps = Warehouse.addMovementsCount(wh);
        check("T19 [V9-A] receive(0) и issue(0) отклоняются IAE без изменения остатка и журнала",
                throwsIAE(() -> wh.receive("NB-01", 0))
                        && throwsIAE(() -> wh.issue("NB-01", 0))
                        && wh.getItem("NB-01").getQuantity() == 14
                        && Warehouse.addMovementsCount(wh) == beforeZeroOps);

        wh.receive("NB-01", 1);
        wh.issue("NB-01", 1);
        StockItem zeroInit = new StockItem("ZP-01", "Zero", Category.NETWORK, 0);
        check("T20 [V9-A] receive(1) и issue(1) разрешены, new StockItem(..., 0) разрешён (R7)",
                wh.getItem("NB-01").getQuantity() == 14 && zeroInit.getQuantity() == 0);

        Warehouse fresh = new Warehouse();
        int cntEmpty = Warehouse.addMovementsCount(fresh);
        fresh.addItem(zeroInit);
        int cntAfterAdd = Warehouse.addMovementsCount(fresh);
        fresh.receive("ZP-01", 10);
        fresh.issue("ZP-01", 4);
        check("T21 [V9-B] addMovementsCount == 0 до операций, addItem не пишет в журнал, после receive/issue == 2",
                cntEmpty == 0 && cntAfterAdd == 0 && Warehouse.addMovementsCount(fresh) == 2);

        check("T22 [V9-B] addMovementsCount(null) -> IAE и equals/hashCode по code",
                throwsIAE(() -> Warehouse.addMovementsCount(null))
                        && new StockItem("K1", "A", Category.DISPLAY, 1).equals(new StockItem("K1", "B", Category.NETWORK, 9)));
    }

    private static void runCsv(Path csv) {
        System.out.println("\n--- Data-driven check: " + csv + " ---");
        if (!Files.exists(csv)) return;
        Warehouse wh = new Warehouse();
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
                    wh.addItem(new StockItem(p[0].trim(), p[1].trim(), Category.valueOf(p[2].trim()), Integer.parseInt(p[3].trim())));
                    actual = "OK:qty=" + wh.getItem(p[0].trim()).getQuantity();
                } catch (Exception e) {
                    actual = "SKIP";
                }
                if (actual.equals(expected) || (expected.startsWith("SKIP:") && "SKIP".equals(actual))) matched++;
                System.out.println("Row " + i + ": " + p[0] + " -> " + actual);
            }
            System.out.println("CSV Summary: " + matched + " / " + total + " MATCH, items=" + wh.itemsCount()
                    + ", movements=" + Warehouse.addMovementsCount(wh));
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
                Warehouse wh = new Warehouse();
                Scanner sc = new Scanner(System.in, StandardCharsets.UTF_8);
                System.out.println("\nИнтерактивный режим (add/receive/issue/movements/exit):");
                while (sc.hasNextLine()) {
                    String s = sc.nextLine().trim();
                    if ("exit".equalsIgnoreCase(s)) break;
                    String[] p = s.split("\\s+");
                    try {
                        switch (p[0].toLowerCase()) {
                            case "add" -> {
                                wh.addItem(new StockItem(p[1], p[2], Category.valueOf(p[3].toUpperCase()), Integer.parseInt(p[4])));
                                System.out.println("OK, items=" + wh.itemsCount());
                            }
                            case "receive" -> {
                                wh.receive(p[1], Integer.parseInt(p[2]));
                                System.out.println("qty=" + wh.getItem(p[1]).getQuantity() + ", movements=" + Warehouse.addMovementsCount(wh));
                            }
                            case "issue" -> {
                                wh.issue(p[1], Integer.parseInt(p[2]));
                                System.out.println("qty=" + wh.getItem(p[1]).getQuantity() + ", movements=" + Warehouse.addMovementsCount(wh));
                            }
                            case "movements" -> System.out.println("movementsCount=" + Warehouse.addMovementsCount(wh));
                            default -> System.out.println("Неизвестная команда");
                        }
                    } catch (Exception e) {
                        System.out.println("Ошибка: " + e.getMessage());
                    }
                }
            }
        }
    }
}
