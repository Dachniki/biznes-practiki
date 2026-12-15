package ru.edu.pr07;

public class DeliveryService {
    private final DeliveryPolicyFactory factory;

    public DeliveryService(DeliveryPolicyFactory factory) {
        if (factory == null) {
            throw new IllegalArgumentException("factory must not be null");
        }
        this.factory = factory;
    }

    public double calculate(DeliveryRequest r) {
        if (r == null || r.type() == null) {
            throw new IllegalArgumentException("request and type must not be null");
        }
        DeliveryPolicy policy = factory.get(r.type());
        if (!policy.supports(r)) {
            throw new IllegalArgumentException("Unsupported delivery request");
        }
        return policy.calculateCost(r);
    }

    // Вариант 9 (Часть Б): расчёт стоимости доставки типа SCHEDULED через service.calculate
    public static double addScheduledCost(DeliveryService service, DeliveryRequest req) {
        if (service == null || req == null) {
            throw new IllegalArgumentException("service and request must not be null");
        }
        DeliveryRequest scheduledReq = new DeliveryRequest(
                DeliveryType.SCHEDULED,
                req.distanceKm(),
                req.weightKg(),
                req.orderAmount()
        );
        return service.calculate(scheduledReq);
    }
}
