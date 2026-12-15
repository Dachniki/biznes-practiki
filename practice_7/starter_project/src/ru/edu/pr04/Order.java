package ru.edu.pr04;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;

public class Order {
    private final Employee employee;
    private final List<OrderItem> items = new ArrayList<>();
    private OrderStatus status = OrderStatus.DRAFT;

    public Order(Employee employee) {
        this.employee = Objects.requireNonNull(employee, "employee is null");
    }

    public void addProduct(Product product, int quantity) {
        checkDraft();
        if (product == null) throw new IllegalArgumentException("product is null");
        for (int i = 0; i < items.size(); i++) {
            OrderItem item = items.get(i);
            if (item.getProduct().getId().equals(product.getId())) {
                item.increase(quantity);
                return;
            }
        }
        items.add(new OrderItem(product, quantity));
    }

    public void removeProduct(String productId) {
        checkDraft();
        if (productId == null || productId.isBlank()) throw new IllegalArgumentException("productId is blank");
        Iterator<OrderItem> it = items.iterator();
        while (it.hasNext()) {
            if (it.next().getProduct().getId().equals(productId)) {
                it.remove();
            }
        }
    }

    // Вариант 9 (Часть А): R9 — сумма заказа с округлением до целых (Math.round)
    public double total() {
        double sum = 0.0;
        for (int i = 0; i < items.size(); i++) {
            sum += items.get(i).getLineTotal();
        }
        return (double) Math.round(sum);
    }

    public void confirm() {
        checkDraft();
        if (items.isEmpty()) throw new IllegalStateException("order is empty");
        this.status = OrderStatus.CONFIRMED;
    }

    private void checkDraft() {
        if (status != OrderStatus.DRAFT) throw new IllegalStateException("order is already confirmed");
    }

    public List<OrderItem> getItems() { return List.copyOf(items); }
    public OrderStatus getStatus() { return status; }
    public Employee getEmployee() { return employee; }
}
