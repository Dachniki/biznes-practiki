package ru.edu.pr11;

public class BonusCalculator {
    public static final double HIGH_KPI_BOUNDARY = 80.0;
    // Вариант 9 (Часть А): максимальная премия ограничена значением 20000.0
    public static final double MAX_BONUS = 20_000.0;

    public double calculate(EmployeePerformance p) {
        if (p == null) {
            throw new IllegalArgumentException("R2: employee performance is null");
        }
        if (p.salary() < 0) {
            throw new IllegalArgumentException("R2: salary must be >= 0");
        }
        if (p.kpiPercent() < 0 || p.kpiPercent() > 100) {
            throw new IllegalArgumentException("R2: kpiPercent must be in [0, 100]");
        }
        if (p.rating() < 1 || p.rating() > 5) {
            throw new IllegalArgumentException("R2: rating must be in [1, 5]");
        }
        if (p.years() < 0) {
            throw new IllegalArgumentException("R2: years must be >= 0");
        }

        double rate = p.kpiPercent() >= HIGH_KPI_BOUNDARY ? 0.15 : 0.05;
        if (p.rating() == 5) {
            rate += 0.05;
        }
        if (p.years() > 5) {
            rate += 0.02;
        }

        double rawBonus = p.salary() * rate;
        return Math.min(MAX_BONUS, rawBonus);
    }
}
