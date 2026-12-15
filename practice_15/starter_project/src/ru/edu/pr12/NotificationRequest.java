package ru.edu.pr12;

// Вариант 9 (Часть А): обязательное поле priority
public record NotificationRequest(ChannelType type, String recipient, String message, Priority priority) {
}
