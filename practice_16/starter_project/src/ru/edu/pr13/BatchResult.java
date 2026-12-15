package ru.edu.pr13;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicInteger;

public class BatchResult {
    private final AtomicInteger success = new AtomicInteger();
    private final ConcurrentMap<String, String> errors = new ConcurrentHashMap<>();
    // Вариант 9 (Часть А): потокобезопасная карта подсчёта успешно обработанных документов по типам
    private final ConcurrentMap<String, AtomicInteger> typeCounts = new ConcurrentHashMap<>();
    private volatile int appliedPoolSize = 1;

    public void registerSuccess() {
        success.incrementAndGet();
    }

    // Вызывается только из основного потока после Future.get() (R3, R4)
    public void registerSuccess(String docType) {
        success.incrementAndGet();
        String key = (docType == null || docType.isBlank()) ? "UNKNOWN" : docType;
        typeCounts.computeIfAbsent(key, k -> new AtomicInteger()).incrementAndGet();
    }

    public void registerError(String id, String msg) {
        String safeId = (id == null || id.isBlank()) ? "unknown" : id;
        String safeMsg = (msg == null || msg.isBlank()) ? "error" : msg;
        errors.put(safeId, safeMsg);
    }

    public int successCount() {
        return success.get();
    }

    public ConcurrentMap<String, String> errors() {
        return errors;
    }

    public ConcurrentMap<String, AtomicInteger> typeCounts() {
        return typeCounts;
    }

    public void setAppliedPoolSize(int appliedPoolSize) {
        this.appliedPoolSize = appliedPoolSize;
    }

    public int appliedPoolSize() {
        return appliedPoolSize;
    }

    // Вариант 9 (Часть Б): возвращает карту количества успешно обработанных документов по типам
    public static ConcurrentMap<String, Integer> addTypeCount(BatchResult r) {
        ConcurrentMap<String, Integer> snapshot = new ConcurrentHashMap<>();
        if (r == null) {
            return snapshot;
        }
        for (Map.Entry<String, AtomicInteger> entry : r.typeCounts().entrySet()) {
            snapshot.put(entry.getKey(), entry.getValue().get());
        }
        return snapshot;
    }
}
