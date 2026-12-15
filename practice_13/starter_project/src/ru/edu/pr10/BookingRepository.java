package ru.edu.pr10;

import java.util.ArrayList;
import java.util.List;

public class BookingRepository {
    private final List<Booking> list = new ArrayList<>();

    public void save(Booking b) {
        if (b == null) {
            throw new IllegalArgumentException("booking is null");
        }
        list.add(b);
    }

    public List<Booking> findByRoom(String roomId) {
        List<Booking> result = new ArrayList<>();
        if (roomId == null) {
            return List.of();
        }
        for (int i = 0; i < list.size(); i++) {
            Booking b = list.get(i);
            if (roomId.equals(b.roomId())) {
                result.add(b);
            }
        }
        return List.copyOf(result);
    }
}
