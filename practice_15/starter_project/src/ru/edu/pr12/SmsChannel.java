package ru.edu.pr12;

public class SmsChannel implements NotificationChannel {
    @Override
    public boolean supports(NotificationRequest r) {
        if (r == null || r.recipient() == null) return false;
        String rec = r.recipient();
        if (rec.length() < 11 || rec.charAt(0) != '+') return false;
        for (int i = 1; i < rec.length(); i++) {
            if (!Character.isDigit(rec.charAt(i))) return false;
        }
        return true;
    }

    @Override
    public NotificationResult send(NotificationRequest r) {
        return new NotificationResult(true, "SMS sent to " + r.recipient());
    }
}
