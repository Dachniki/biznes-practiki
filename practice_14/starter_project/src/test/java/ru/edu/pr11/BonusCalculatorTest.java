package ru.edu.pr11;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BonusCalculatorTest {

    @Test
    void basicHighKpiCalculation() {
        BonusCalculator calc = new BonusCalculator();
        double bonus = calc.calculate(new EmployeePerformance(100_000.0, 80.0, 4, 2));
        assertEquals(15_000.0, bonus, 0.01);
    }

    @Test
    void bonusWithRatingFiveReachesCapBoundary() {
        BonusCalculator calc = new BonusCalculator();
        assertEquals(20_000.0, calc.calculate(new EmployeePerformance(100_000.0, 80.0, 5, 2)), 0.01);
    }

    @Test
    void bonusExceedingLimitIsCappedAtTwentyThousand() {
        BonusCalculator calc = new BonusCalculator();
        assertEquals(20_000.0, calc.calculate(new EmployeePerformance(100_000.0, 80.0, 5, 6)), 0.01);
        assertEquals(20_000.0, calc.calculate(new EmployeePerformance(200_000.0, 80.0, 4, 2)), 0.01);
    }

    // Вариант 9 (Часть Б): параметризованный тест граничных значений KPI и потолка премии
    @ParameterizedTest
    @CsvSource({
            "100000.0, 79.99, 4, 2, 5000.0",
            "100000.0, 80.00, 4, 2, 15000.0",
            "100000.0, 80.00, 5, 2, 20000.0",
            "100000.0, 80.00, 5, 6, 20000.0",
            "200000.0, 80.00, 4, 2, 20000.0"
    })
    void addParameterizedBoundaryTest(double salary, double kpi, int rating, int years, double expected) {
        BonusCalculator calc = new BonusCalculator();
        assertEquals(expected, calc.calculate(new EmployeePerformance(salary, kpi, rating, years)), 0.01);
    }

    @Test
    void negativeSalaryMustBeRejected() {
        BonusCalculator calc = new BonusCalculator();
        assertThrows(IllegalArgumentException.class,
                () -> calc.calculate(new EmployeePerformance(-1.0, 80.0, 4, 2)));
    }

    @Test
    void negativeKpiMustBeRejected() {
        BonusCalculator calc = new BonusCalculator();
        assertThrows(IllegalArgumentException.class,
                () -> calc.calculate(new EmployeePerformance(100_000.0, -1.0, 4, 2)));
    }

    @Test
    void kpiAboveHundredMustBeRejected() {
        BonusCalculator calc = new BonusCalculator();
        assertThrows(IllegalArgumentException.class,
                () -> calc.calculate(new EmployeePerformance(100_000.0, 101.0, 4, 2)));
    }

    @Test
    void ratingOutOfRangeMustBeRejected() {
        BonusCalculator calc = new BonusCalculator();
        assertThrows(IllegalArgumentException.class,
                () -> calc.calculate(new EmployeePerformance(100_000.0, 80.0, 0, 2)));
        assertThrows(IllegalArgumentException.class,
                () -> calc.calculate(new EmployeePerformance(100_000.0, 80.0, 6, 2)));
    }

    @Test
    void negativeYearsMustBeRejected() {
        BonusCalculator calc = new BonusCalculator();
        assertThrows(IllegalArgumentException.class,
                () -> calc.calculate(new EmployeePerformance(100_000.0, 80.0, 4, -1)));
    }

    @Test
    void zeroSalaryAndYearsFiveBoundary() {
        BonusCalculator calc = new BonusCalculator();
        assertEquals(0.0, calc.calculate(new EmployeePerformance(0.0, 80.0, 5, 6)), 0.01);
        assertEquals(15_000.0, calc.calculate(new EmployeePerformance(100_000.0, 80.0, 4, 5)), 0.01);
        assertEquals(17_000.0, calc.calculate(new EmployeePerformance(100_000.0, 80.0, 4, 6)), 0.01);
    }
}
