package ru.edu.pr05;

import java.time.LocalDate;

public class BusinessTrip {
    private final String id;
    private final LocalDate start;
    private final LocalDate end;
    private TripStatus status = TripStatus.DRAFT;
    private String rejectionReason;
    // Вариант 9 (Часть А и Б): дата отправки заявки на согласование
    private LocalDate submittedDate;

    public BusinessTrip(String id, LocalDate start, LocalDate end) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("id is null or blank");
        if (start == null || end == null || start.isAfter(end)) throw new IllegalArgumentException("start must be <= end");
        this.id = id.trim();
        this.start = start;
        this.end = end;
    }

    public void submit() {
        submit(LocalDate.now());
    }

    void submit(LocalDate submitDate) {
        if (status != TripStatus.DRAFT) {
            throw new IllegalStateException("Ошибка перехода: " + status + " → SUBMITTED недопустим");
        }
        this.submittedDate = (submitDate != null) ? submitDate : LocalDate.now();
        this.status = TripStatus.SUBMITTED;
    }

    public void approve() {
        approve(LocalDate.now());
    }

    // Вариант 9 (Часть А): approve разрешён только минимум через 1 день после submit (не в день submit)
    void approve(LocalDate approvalDate) {
        if (status != TripStatus.SUBMITTED) {
            throw new IllegalStateException("Ошибка перехода: " + status + " → APPROVED недопустим");
        }
        LocalDate checkDate = (approvalDate != null) ? approvalDate : LocalDate.now();
        if (submittedDate == null || !checkDate.isAfter(submittedDate)) {
            throw new IllegalStateException("R5: нельзя утвердить заявку в день отправки (требуется >= 1 день в SUBMITTED)");
        }
        this.status = TripStatus.APPROVED;
    }

    public void reject(String reason) {
        if (status != TripStatus.SUBMITTED) {
            throw new IllegalStateException("Ошибка перехода: " + status + " → REJECTED недопустим");
        }
        if (reason == null || reason.length() < 10) {
            int len = (reason == null) ? 0 : reason.length();
            throw new IllegalArgumentException("rejectionReason must be at least 10 characters, got " + len);
        }
        this.rejectionReason = reason;
        this.status = TripStatus.REJECTED;
    }

    public void cancel() {
        if (status == TripStatus.REJECTED || status == TripStatus.COMPLETED || status == TripStatus.CANCELLED) {
            throw new IllegalStateException("Ошибка перехода: " + status + " → CANCELLED недопустим");
        }
        this.status = TripStatus.CANCELLED;
    }

    public void complete() {
        complete(LocalDate.now());
    }

    public void complete(LocalDate today) {
        if (status != TripStatus.APPROVED) {
            throw new IllegalStateException("Ошибка перехода: " + status + " → COMPLETED недопустим");
        }
        if (today == null || today.isBefore(end)) {
            throw new IllegalStateException("complete возможен только после " + end);
        }
        this.status = TripStatus.COMPLETED;
    }

    public String getId() { return id; }
    public LocalDate getStart() { return start; }
    public LocalDate getEnd() { return end; }
    public TripStatus getStatus() { return status; }
    public String getRejectionReason() { return rejectionReason; }
    public LocalDate getSubmittedDate() { return submittedDate; }

    @Override
    public String toString() {
        return "BusinessTrip{id='" + id + "', start=" + start + ", end=" + end
                + ", status=" + status + ", submittedDate=" + submittedDate + "}";
    }
}
