package ru.edu.pr12;

public class NotificationService {
    private final ChannelFactory factory;

    public NotificationService(ChannelFactory factory) {
        if (factory == null) {
            throw new IllegalArgumentException("factory must not be null");
        }
        this.factory = factory;
    }

    public NotificationResult notify(NotificationRequest r) {
        if (r == null || r.type() == null) {
            return new NotificationResult(false, "invalid type");
        }
        if (r.priority() == null) {
            return new NotificationResult(false, "invalid priority");
        }
        if (r.message() == null || r.message().isBlank()) {
            return new NotificationResult(false, "empty message");
        }
        NotificationChannel channel = factory.get(r.type());
        if (channel == null || !channel.supports(r)) {
            return new NotificationResult(false, "invalid recipient");
        }
        NotificationResult res = channel.send(r);
        if (!res.success()) {
            return res;
        }
        // Вариант 9 (Часть А): приоритет используется в NotificationService без изменения контракта канала
        return new NotificationResult(true, res.details() + " [priority=" + r.priority() + "]");
    }
}
