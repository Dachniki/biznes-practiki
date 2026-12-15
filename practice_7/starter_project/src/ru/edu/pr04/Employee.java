package ru.edu.pr04;

public record Employee(String id, String fullName) {
    public Employee {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("id is null or blank");
        if (fullName == null || fullName.isBlank()) throw new IllegalArgumentException("fullName is null or blank");
    }
}
