package ru.edu.pr07;

public class ExpressPolicy implements DeliveryPolicy {
    public static final double MAX_WEIGHT_KG = 10.0;

    @Override
    public boolean supports(DeliveryRequest request) {
        return request != null
                && request.type() == DeliveryType.EXPRESS
                && request.weightKg() >= 0
                && request.weightKg() <= MAX_WEIGHT_KG
                && request.distanceKm() >= 0
                && request.orderAmount() >= 0;
    }

    @Override
    public double calculateCost(DeliveryRequest request) {
        return Math.max(1000.0, request.distanceKm() * 100.0) + request.orderAmount() * 0.01;
    }
}
