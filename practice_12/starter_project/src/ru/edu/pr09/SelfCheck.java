package ru.edu.pr09;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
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

    private static void runUnitTests() {
        SalesAnalyticsService service = new SalesAnalyticsService();

        Sale demo = new Sale("S-01", "Иванов", "Москва", 50000.0);
        System.out.println("DEMO Sale record: id=" + demo.id()
                + ", manager=" + demo.manager()
                + ", region=" + demo.region()
                + ", amount=" + demo.amount());

        List<Sale> sales = new ArrayList<>(List.of(
                new Sale("S1", "Ivanov", "Moscow", 150000.0),
                new Sale("S2", "Petrov", "SPb", 80000.0),
                new Sale("S3", "Ivanov", "Moscow", 240000.0),
                new Sale("S4", "Sidorov", "Kazan", 30000.0)
        ));

        check("T01 topSales(min=50000, limit=3) -> 3 сделки",
                service.topSales(sales, 50000.0, 3).size() == 3
                        && "S3".equals(service.topSales(sales, 50000.0, 3).get(0).id()));
        check("T02 topSales пустой список -> пустой List", service.topSales(List.of(), 50000, 3).isEmpty());
        check("T03 topSales все ниже порога -> пустой List", service.topSales(sales, 500000, 3).isEmpty());
        check("T04 topSales limit=2 -> размер 2", service.topSales(sales, 0, 2).size() == 2);
        check("T05 topSales не меняет исходный список", sales.size() == 4);

        check("T06 maxSale -> S3", service.maxSale(sales).map(Sale::id).orElse("").equals("S3"));
        check("T07 maxSale пустой список -> Optional.empty", service.maxSale(List.of()).isEmpty());
        check("T08 maxSale одна продажа", service.maxSale(List.of(demo)).isPresent());

        Map<String, Double> totals = service.totalsByManager(sales);
        check("T09 totalsByManager (Ivanov=390000)",
                totals.size() == 3 && Math.abs(totals.get("Ivanov") - 390000.0) < 0.01);
        check("T10 totalsByManager пустой список -> пустая Map", service.totalsByManager(List.of()).isEmpty());
        check("T11 totalsByManager один менеджер", service.totalsByManager(List.of(demo)).size() == 1);

        check("T12 averageByRegion Moscow == 195000.0",
                Math.abs(service.averageByRegion(sales, "Moscow") - 195000.0) < 0.01);
        check("T13 averageByRegion несуществующий регион == 0.0",
                Math.abs(service.averageByRegion(sales, "Omsk") - 0.0) < 0.01);
        check("T14 averageByRegion пустой список == 0.0",
                Math.abs(service.averageByRegion(List.of(), "Moscow") - 0.0) < 0.01);

        List<Sale> ties = List.of(
                new Sale("A", "Z-Mgr", "R", 100000),
                new Sale("B", "A-Mgr", "R", 100000),
                new Sale("C", "B-Mgr", "R", 200000)
        );
        List<Sale> sorted = service.topSales(ties, 0, 3);
        check("T15 Comparator по убыванию суммы", "B-Mgr".equals(sorted.get(0).manager()));
        check("T16 Comparator thenComparing по менеджеру", "A-Mgr".equals(sorted.get(1).manager()));
        check("T17 R5 отсутствие побочных эффектов", ties.size() == 3);
        check("T18 Stream возвращает новую коллекцию", sorted != ties);

        // Тесты Варианта 9 (Часть А и Часть Б)
        Map<String, Optional<Sale>> maxByReg = service.maxSaleByRegion(sales);
        check("T19 [V9-A] maxSaleByRegion находит максимум для каждого региона",
                maxByReg.size() == 3
                        && maxByReg.get("Moscow").map(Sale::id).orElse("").equals("S3")
                        && maxByReg.get("SPb").map(Sale::id).orElse("").equals("S2")
                        && maxByReg.get("Kazan").map(Sale::id).orElse("").equals("S4"));

        Map<String, Optional<Sale>> emptyMaxReg = service.maxSaleByRegion(List.of());
        check("T20 [V9-A] maxSaleByRegion для пустого/null списка -> пустая Map",
                emptyMaxReg != null && emptyMaxReg.isEmpty() && service.maxSaleByRegion(null).isEmpty());

        Map<String, Long> countByReg = service.countSalesByRegion(sales);
        check("T21 [V9-B] countSalesByRegion подсчитывает количество сделок по регионам",
                countByReg.get("Moscow") == 2L && countByReg.get("SPb") == 1L && countByReg.get("Kazan") == 1L);

        Map<String, Long> emptyCountReg = service.countSalesByRegion(List.of());
        check("T22 [V9-B] countSalesByRegion для пустого списка -> пустая Map (не null), список неизменен",
                emptyCountReg != null && emptyCountReg.isEmpty() && sales.size() == 4);
    }

    private static List<Sale> loadCsv(Path csv) {
        List<Sale> list = new ArrayList<>();
        try {
            List<String> lines = Files.readAllLines(csv, StandardCharsets.UTF_8);
            for (int i = 1; i < lines.size(); i++) {
                String line = lines.get(i).trim();
                if (line.isEmpty()) continue;
                String[] p = line.split(";", -1);
                if (p.length >= 4) {
                    list.add(new Sale(p[0].trim(), p[1].trim(), p[2].trim(), Double.parseDouble(p[3].trim())));
                }
            }
        } catch (Exception e) {
            System.out.println("CSV Error: " + e.getMessage());
        }
        return list;
    }

    private static void runCsv(Path csv) {
        System.out.println("\n--- Data-driven check: " + csv + " ---");
        if (!Files.exists(csv)) return;
        List<Sale> sales = loadCsv(csv);
        SalesAnalyticsService service = new SalesAnalyticsService();
        System.out.println("Загружено сделок: " + sales.size());
        System.out.println("Топ-3 сделки (>= 50000): " + service.topSales(sales, 50000.0, 3));
        System.out.println("Макс. по регионам (maxSaleByRegion): " + service.maxSaleByRegion(sales));
        System.out.println("Количество по регионам (countSalesByRegion): " + service.countSalesByRegion(sales));
        System.out.printf(Locale.US, "Среднее Moscow: %.2f%n", service.averageByRegion(sales, "Moscow"));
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
                SalesAnalyticsService service = new SalesAnalyticsService();
                List<Sale> sales = loadCsv(csv);
                Scanner sc = new Scanner(System.in, StandardCharsets.UTF_8);
                System.out.println("\nИнтерактивный режим (регион) или 'exit':");
                while (sc.hasNextLine()) {
                    String reg = sc.nextLine().trim();
                    if (reg.isEmpty() || "exit".equalsIgnoreCase(reg)) break;
                    System.out.println("Максимум: " + service.maxSaleByRegion(sales).get(reg)
                            + ", всего сделок: " + service.countSalesByRegion(sales).getOrDefault(reg, 0L));
                }
            }
        }
    }
}
