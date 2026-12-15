package ru.edu.pr04;

public class OrderService {
    public Order createOrder(Employee employee) {
        return new Order(employee);
    }

    // Вариант 9 (Часть Б): итог заказа, округлённый до целого
    public long addRoundedTotal(Order order) {
        if (order == null) {
            throw new IllegalArgumentException("order is null");
        }
        return Math.round(order.total());
    }
}
