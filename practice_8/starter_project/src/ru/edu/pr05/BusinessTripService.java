package ru.edu.pr05;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class BusinessTripService {
    private final List<BusinessTrip> trips = new ArrayList<>();

    public BusinessTrip create(String id, LocalDate start, LocalDate end) {
        BusinessTrip t = new BusinessTrip(id, start, end);
        trips.add(t);
        return t;
    }

    public List<BusinessTrip> findByStatus(TripStatus status) {
        List<BusinessTrip> out = new ArrayList<>();
        for (int i = 0; i < trips.size(); i++) {
            if (trips.get(i).getStatus() == status) out.add(trips.get(i));
        }
        return List.copyOf(out);
    }

    public List<BusinessTrip> getAllTrips() {
        return List.copyOf(trips);
    }

    // Вариант 9 (Часть Б): дата submit
    public LocalDate addSubmittedDate(BusinessTrip trip) {
        if (trip == null) {
            throw new IllegalArgumentException("trip is null");
        }
        return trip.getSubmittedDate();
    }
}
