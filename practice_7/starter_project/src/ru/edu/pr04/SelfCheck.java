package ru.edu.pr04;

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

    private static boolean throwsIAE(Runnable r) {
        try { r.run(); return false; } catch (IllegalArgumentException e) { return true; }
    }

    private static boolean throwsISE(Runnable r) {
        try { r.run(); return false; } catch (IllegalStateException e) { return true; }
    }

    private static void runUnitTests() {
        OrderService service = new OrderService();
        Employee emp = new Employee("E-09", "Щеглов Никита");

        Product m01 = new Product("M01", "Monitor", 32990.0);
        System.out.println("DEMO Product: id=" + m01.getId() + ", name=" + m01.getName() + ", price=" + m01.getPrice());

        check("T01 Product valid", "M01".equals(m01.getId()) && m01.getPrice() == 32990.0);
        check("T02 Product empty id -> IAE", throwsIAE(() -> new Product("", "X", 10)));
        check("T03 Product null id -> IAE", throwsIAE(() -> new Product(null, "X", 10)));
        check("T04 Product empty name -> IAE", throwsIAE(() -> new Product("X", " ", 10)));
        check("T05 Product price=0 -> IAE", throwsIAE(() -> new Product("X", "Y", 0)));
        check("T06 Product price<0 -> IAE", throwsIAE(() -> new Product("X", "Y", -1)));

        OrderItem item = new OrderItem(m01, 2);
        check("T07 OrderItem.getLineTotal", Math.abs(item.getLineTotal() - 65980.0) < 0.01);
        check("T08 OrderItem product=null -> IAE", throwsIAE(() -> new OrderItem(null, 1)));
        check("T09 OrderItem qty=0 -> IAE", throwsIAE(() -> new OrderItem(m01, 0)));
        check("T10 OrderItem qty=101 -> IAE", throwsIAE(() -> new OrderItem(m01, 101)));
        item.increase(3);
        check("T11 OrderItem.increase(3) -> 5", item.getQuantity() == 5);
        check("T12 OrderItem.increase > 100 -> IAE", throwsIAE(() -> item.increase(96)));

        boolean npe = false;
        try { service.createOrder(null); } catch (NullPointerException e) { npe = true; }
        check("T13 Order(null employee) -> NPE", npe);

        Order o = service.createOrder(emp);
        Product p1 = new Product("P1", "Cable", 500.0);
        o.addProduct(p1, 2);
        o.addProduct(new Product("P1", "Cable", 500.0), 3);
        check("T14 Дубликаты объединяются (R7): 1 позиция, qty=5", o.getItems().size() == 1 && o.getItems().get(0).getQuantity() == 5);
        check("T15 Order.total()", o.total() == 2500.0);

        boolean unmod = false;
        try { o.getItems().add(item); } catch (UnsupportedOperationException e) { unmod = true; }
        check("T16 Order.getItems() неизменяем (R11)", unmod);

        Order empty = service.createOrder(emp);
        check("T17 confirm() на пустом заказе -> ISE", throwsISE(empty::confirm));

        o.confirm();
        check("T18 После confirm() addProduct/removeProduct -> ISE (R8)",
                throwsISE(() -> o.addProduct(m01, 1)) && throwsISE(() -> o.removeProduct("P1")));

        // 19-22: Вариант 9 (Часть А и Часть Б)
        Order oDown = service.createOrder(emp);
        oDown.addProduct(new Product("F1", "Part1", 100.49), 1);
        Order oUp = service.createOrder(emp);
        oUp.addProduct(new Product("F2", "Part2", 100.50), 1);
        check("T19 [V9-A] Округление Order.total(): 100.49 -> 100.0; 100.50 -> 101.0",
                oDown.total() == 100.0 && oUp.total() == 101.0);

        check("T20 [V9-A] Пустой заказ total() == 0.0", empty.total() == 0.0);

        Order oSum = service.createOrder(emp);
        oSum.addProduct(new Product("A", "Item A", 10.4), 1);
        oSum.addProduct(new Product("B", "Item B", 20.3), 1);
        check("T21 [V9-B] addRoundedTotal(10.4 + 20.3) == 31L",
                service.addRoundedTotal(oSum) == 31L && service.addRoundedTotal(oDown) == 100L);

        check("T22 [V9-B] addRoundedTotal(empty) == 0L и null -> IAE",
                service.addRoundedTotal(empty) == 0L && throwsIAE(() -> service.addRoundedTotal(null)));
    }

    private static void runCsv(OrderService service, Employee emp, Path csv) {
        System.out.println("\n--- Data-driven check: " + csv + " ---");
        if (!Files.exists(csv)) return;
        Order order = service.createOrder(emp);
        int totalRows = 0, matched = 0;
        try {
            List<String> lines = Files.readAllLines(csv, StandardCharsets.UTF_8);
            for (int i = 1; i < lines.size(); i++) {
                String line = lines.get(i).trim();
                if (line.isEmpty() || line.startsWith("TOTAL;")) continue;
                totalRows++;
                String[] p = line.split(";", -1);
                String expected = p[4].trim();
                String actual;
                try {
                    Product prod = new Product(p[0].trim(), p[1].trim(), Double.parseDouble(p[2].trim()));
                    int qty = Integer.parseInt(p[3].trim());
                    boolean exists = false;
                    for (OrderItem it : order.getItems()) {
                        if (it.getProduct().getId().equals(prod.getId())) {
                            exists = true;
                            break;
                        }
                    }
                    order.addProduct(prod, qty);
                    int newQty = 0;
                    for (OrderItem it : order.getItems()) {
                        if (it.getProduct().getId().equals(prod.getId())) {
                            newQty = it.getQuantity();
                            break;
                        }
                    }
                    actual = exists ? "OK:merged,qty=" + newQty : "OK:qty=" + newQty;
                } catch (Exception e) {
                    actual = "SKIP";
                }
                if (actual.equals(expected) || (expected.startsWith("SKIP:") && "SKIP".equals(actual))) matched++;
                System.out.println("Row " + i + ": " + p[0] + " -> " + actual);
            }
            System.out.printf(Locale.US, "CSV Summary: matched=%d/%d, positions=%d, roundedTotal=%d%n",
                    matched, totalRows, order.getItems().size(), service.addRoundedTotal(order));
        } catch (Exception e) {
            System.out.println("CSV error: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        runUnitTests();
        System.out.println("\nUNIT TESTS SUMMARY: " + passed + " / " + (passed + failed) + " PASS");
        if (failed > 0) System.exit(1);

        OrderService svc = new OrderService();
        Employee emp = new Employee("E-09", "Щеглов Никита");
        Path csv = Path.of("data", "sample.csv");
        if (!Files.exists(csv)) csv = Path.of("..", "data", "sample.csv");
        runCsv(svc, emp, csv);

        for (String arg : args) {
            if ("--interactive".equals(arg)) {
                Order order = svc.createOrder(emp);
                Scanner sc = new Scanner(System.in, StandardCharsets.UTF_8);
                System.out.println("\nИнтерактивный режим (id;name;price;qty), 'confirm' или 'exit':");
                while (sc.hasNextLine()) {
                    String s = sc.nextLine().trim();
                    if ("exit".equalsIgnoreCase(s)) break;
                    if ("confirm".equalsIgnoreCase(s)) {
                        order.confirm();
                        System.out.println("Подтверждён, total=" + svc.addRoundedTotal(order));
                        continue;
                    }
                    String[] p = s.split(";", -1);
                    if (p.length != 4) continue;
                    try {
                        order.addProduct(new Product(p[0].trim(), p[1].trim(), Double.parseDouble(p[2].trim())),
                                Integer.parseInt(p[3].trim()));
                        System.out.println("Позиций: " + order.getItems().size() + ", total=" + svc.addRoundedTotal(order));
                    } catch (Exception e) {
                        System.out.println("Ошибка: " + e.getMessage());
                    }
                }
            }
        }
    }
}
