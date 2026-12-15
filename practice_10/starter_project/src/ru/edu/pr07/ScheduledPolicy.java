package ru.edu.pr07;

// Вариант 9 (Часть А): политика плановой доставки SCHEDULED (supports все допустимые запросы, cost = distance * 40)
public class ScheduledPolicy implements DeliveryPolicy {
    public static final double RATE_PER_KM = 40.0;

    @Override
    public boolean supports(DeliveryRequest request) {
        return request != null
                && request.distanceKm() >= 0
                && request.weightKg() >= 0
                && request.orderAmount() >= 0;
    }

    @Override
    public double calculateCost(DeliveryRequest request) {
        return request.distanceKm() * RATE_PER_KM;
    }
}
