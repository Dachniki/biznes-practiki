package ru.edu.pr12;

public class EmailChannel implements NotificationChannel {
    @Override
    public boolean supports(NotificationRequest r) {
        if (r == null || r.recipient() == null || r.recipient().isBlank()) return false;
        String rec = r.recipient();
        int at = rec.indexOf('@');
        return rec.equals(rec.trim()) && at > 0 && at < rec.length() - 1;
    }

    @Override
    public NotificationResult send(NotificationRequest r) {
        return new NotificationResult(true, "EMAIL sent to " + r.recipient());
    }
}
