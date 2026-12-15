package ru.edu.pr12;

public class ChannelFactory {
    public NotificationChannel get(ChannelType t) {
        if (t == null) {
            throw new IllegalArgumentException("ChannelType must not be null");
        }
        return switch (t) {
            case EMAIL -> new EmailChannel();
            case SMS -> new SmsChannel();
            case INTERNAL -> new InternalChannel();
        };
    }
}
