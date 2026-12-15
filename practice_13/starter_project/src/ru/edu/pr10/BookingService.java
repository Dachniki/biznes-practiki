package ru.edu.pr10;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class BookingService {
    public static final Duration MIN_DURATION = Duration.ofMinutes(15);
    public static final Duration MAX_DURATION = Duration.ofHours(8);
    // Вариант 9 (Часть А): буфер между бронированиями = 20 минут
    public static final Duration BUFFER_DURATION = Duration.ofMinutes(20);

    private final BookingRepository repo;

    public BookingService(BookingRepository repo) {
        this.repo = repo;
    }

    public Booking book(String id, String room, LocalDateTime start, LocalDateTime end, LocalDateTime now) {
        if (id == null || id.isBlank() || room == null || room.isBlank()
                || start == null || end == null || now == null) {
            throw new IllegalArgumentException("booking arguments must not be empty");
        }

        if (!end.isAfter(start)) {
            throw new IllegalArgumentException("R1: end must be after start");
        }

        Duration d = Duration.between(start, end);
        if (d.compareTo(MIN_DURATION) < 0 || d.compareTo(MAX_DURATION) > 0) {
            throw new IllegalArgumentException("R2: duration must be between 15 minutes and 8 hours");
        }

        if (start.isBefore(now)) {
            throw new IllegalArgumentException("R5: booking cannot start in the past");
        }

        if (!isAvailable(room, start, end)) {
            throw new IllegalArgumentException("R3: room is not available");
        }

        // Вариант 9 (Часть А): после R3 проверяем 20-минутный буфер до/после существующих броней
        List<Booking> existing = repo.findByRoom(room);
        for (int i = 0; i < existing.size(); i++) {
            Booking b = existing.get(i);
            boolean conflictWithBuffer = start.isBefore(b.end().plus(BUFFER_DURATION))
                    && end.isAfter(b.start().minus(BUFFER_DURATION));
            if (conflictWithBuffer) {
                throw new IllegalArgumentException("R3: room is not available");
            }
        }

        Booking created = new Booking(id, room, start, end);
        repo.save(created);
        return created;
    }

    public boolean isAvailable(String room, LocalDateTime start, LocalDateTime end) {
        List<Booking> existing = repo.findByRoom(room);
        for (int i = 0; i < existing.size(); i++) {
            if (overlaps(existing.get(i), start, end)) {
                return false;
            }
        }
        return true;
    }

    boolean overlaps(Booking b, LocalDateTime start, LocalDateTime end) {
        return start.isBefore(b.end()) && b.start().isBefore(end);
    }

    // Вариант 9 (Часть Б): оценка загрузки комнаты в заданную дату (доля суток от 0.0 до 1.0)
    public double addUtilization(String room, LocalDate date) {
        if (room == null || room.isBlank() || date == null) {
            return 0.0;
        }
        List<Booking> existing = repo.findByRoom(room);
        long totalMinutes = 0;
        for (int i = 0; i < existing.size(); i++) {
            Booking b = existing.get(i);
            if (date.equals(b.start().toLocalDate())) {
                totalMinutes += b.duration().toMinutes();
            }
        }
        double ratio = (double) totalMinutes / 1440.0;
        return Math.min(1.0, ratio);
    }
}
