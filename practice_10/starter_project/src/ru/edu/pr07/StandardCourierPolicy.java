package ru.edu.pr07;

public class StandardCourierPolicy implements DeliveryPolicy {
    public static final double MAX_WEIGHT_KG = 20.0;

    @Override
    public boolean supports(DeliveryRequest request) {
        return request != null
                && request.type() == DeliveryType.STANDARD
                && request.weightKg() >= 0
                && request.weightKg() <= MAX_WEIGHT_KG
                && request.distanceKm() >= 0;
    }

    @Override
    public double calculateCost(DeliveryRequest request) {
        return Math.max(500.0, request.distanceKm() * 50.0);
    }
}
