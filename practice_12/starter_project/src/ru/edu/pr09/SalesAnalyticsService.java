package ru.edu.pr09;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public class SalesAnalyticsService {

    public List<Sale> topSales(List<Sale> sales, double min, int limit) {
        if (sales == null || limit <= 0) {
            return List.of();
        }
        return sales.stream()
                .filter(s -> s != null && s.amount() >= min)
                .sorted(Comparator.comparingDouble(Sale::amount).reversed()
                        .thenComparing(Sale::manager))
                .limit(limit)
                .collect(Collectors.toList());
    }

    public Optional<Sale> maxSale(List<Sale> sales) {
        if (sales == null) {
            return Optional.empty();
        }
        return sales.stream()
                .filter(s -> s != null)
                .max(Comparator.comparingDouble(Sale::amount));
    }

    public Map<String, Double> totalsByManager(List<Sale> sales) {
        if (sales == null) {
            return Map.of();
        }
        return sales.stream()
                .filter(s -> s != null)
                .collect(Collectors.groupingBy(
                        Sale::manager,
                        Collectors.summingDouble(Sale::amount)
                ));
    }

    public double averageByRegion(List<Sale> sales, String region) {
        if (sales == null || region == null) {
            return 0.0;
        }
        return sales.stream()
                .filter(s -> s != null && region.equals(s.region()))
                .mapToDouble(Sale::amount)
                .average()
                .orElse(0.0);
    }

    // Вариант 9 (Часть А и сигнатура): максимальная продажа по каждому региону
    public Map<String, Optional<Sale>> maxSaleByRegion(List<Sale> sales) {
        if (sales == null || sales.isEmpty()) {
            return Map.of();
        }
        return sales.stream()
                .filter(s -> s != null)
                .collect(Collectors.groupingBy(
                        Sale::region,
                        Collectors.maxBy(Comparator.comparingDouble(Sale::amount))
                ));
    }

    // Вариант 9 (Часть Б): количество сделок по каждому региону
    public Map<String, Long> countSalesByRegion(List<Sale> sales) {
        if (sales == null || sales.isEmpty()) {
            return Map.of();
        }
        return sales.stream()
                .filter(s -> s != null)
                .collect(Collectors.groupingBy(
                        Sale::region,
                        Collectors.counting()
                ));
    }
}
