package ru.edu.pr06;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Warehouse {
    private final Map<String, StockItem> items = new HashMap<>();
    private final List<StockMovement> movements = new ArrayList<>();

    public void addItem(StockItem item) {
        if (item == null) throw new IllegalArgumentException("item is null");
        if (items.containsKey(item.getCode())) {
            throw new IllegalArgumentException("code already exists: " + item.getCode());
        }
        items.put(item.getCode(), item);
    }

    // Вариант 9 (Часть А): нулевые операции (quantity == 0) и q <= 0 запрещены IllegalArgumentException
    public void receive(String code, int q) {
        if (code == null) throw new IllegalArgumentException("code is null");
        if (q <= 0) {
            throw new IllegalArgumentException("R3: quantity must be > 0 (zero operation not allowed)");
        }
        StockItem item = items.get(code);
        if (item == null) throw new IllegalArgumentException("code not found: " + code);
        item.increase(q);
        movements.add(new StockMovement(code, MovementType.RECEIVE, q));
    }

    // Вариант 9 (Часть А): нулевые операции (quantity == 0) и q <= 0 запрещены IllegalArgumentException
    public void issue(String code, int q) {
        if (code == null) throw new IllegalArgumentException("code is null");
        if (q <= 0) {
            throw new IllegalArgumentException("R3: quantity must be > 0 (zero operation not allowed)");
        }
        StockItem item = items.get(code);
        if (item == null) throw new IllegalArgumentException("code not found: " + code);
        item.decrease(q);
        movements.add(new StockMovement(code, MovementType.ISSUE, q));
    }

    public List<StockItem> findByCategory(Category c) {
        List<StockItem> result = new ArrayList<>();
        if (c == null) return result;
        for (StockItem item : items.values()) {
            if (item.getCategory() == c) result.add(item);
        }
        return result;
    }

    public Map<Category, Integer> totalsByCategory() {
        Map<Category, Integer> totals = new HashMap<>();
        for (StockItem item : items.values()) {
            Category c = item.getCategory();
            Integer cur = totals.get(c);
            totals.put(c, (cur == null ? 0 : cur) + item.getQuantity());
        }
        return totals;
    }

    // Вариант 9 (Часть Б): количество складских операций из movements.size()
    public static int addMovementsCount(Warehouse wh) {
        if (wh == null) {
            throw new IllegalArgumentException("warehouse is null");
        }
        return wh.movements.size();
    }

    public int itemsCount() { return items.size(); }
    public int movementsCount() { return movements.size(); }
    public StockItem getItem(String code) { return items.get(code); }
}
