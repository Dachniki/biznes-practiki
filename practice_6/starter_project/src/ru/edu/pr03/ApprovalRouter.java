package ru.edu.pr03;

public class ApprovalRouter {
    public static final long FINANCE_LIMIT = 500_000L;

    public ApprovalRoute route(long amount, boolean urgent, RiskLevel risk, boolean containsPersonalData) {
        if (amount < 0) {
            throw new IllegalArgumentException("amount must be >= 0, got " + amount);
        }
        if (risk == null) {
            throw new IllegalArgumentException("risk is null");
        }
        if (containsPersonalData) {
            return ApprovalRoute.SECURITY_REVIEW;
        }
        // Вариант 9 (Часть А): urgent && HIGH направляется в URGENT_DIRECTOR (до обычного DIRECTOR_REVIEW)
        if (addUrgentDirectorFlag(urgent, risk)) {
            return ApprovalRoute.URGENT_DIRECTOR;
        }
        if (risk == RiskLevel.HIGH) {
            return ApprovalRoute.DIRECTOR_REVIEW;
        }
        if (amount >= FINANCE_LIMIT) {
            return ApprovalRoute.FINANCE_REVIEW;
        }
        if (urgent) {
            return ApprovalRoute.FAST_TRACK;
        }
        return ApprovalRoute.STANDARD;
    }

    // Вариант 9 (Часть Б): признак срочной заявки с высоким риском
    public boolean addUrgentDirectorFlag(boolean urgent, RiskLevel risk) {
        return urgent && risk == RiskLevel.HIGH;
    }
}
