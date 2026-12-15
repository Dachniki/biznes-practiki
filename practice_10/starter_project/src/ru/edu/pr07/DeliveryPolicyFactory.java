package ru.edu.pr07;

public class DeliveryPolicyFactory {
    public DeliveryPolicy get(DeliveryType type) {
        if (type == null) {
            throw new IllegalArgumentException("DeliveryType must not be null");
        }
        return switch (type) {
            case STANDARD -> new StandardCourierPolicy();
            case EXPRESS -> new ExpressPolicy();
            case PICKUP -> new PickupPolicy();
            case SCHEDULED -> new ScheduledPolicy();
        };
    }
}
