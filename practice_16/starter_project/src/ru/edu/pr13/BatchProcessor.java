package ru.edu.pr13;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

public class BatchProcessor {
    public static final int MIN_POOL_SIZE = 1;
    public static final int MAX_POOL_SIZE = 8;

    private final DocumentProcessor processor;
    private volatile ExecutorService lastExecutor;

    public BatchProcessor(DocumentProcessor processor) {
        if (processor == null) {
            throw new IllegalArgumentException("processor is null");
        }
        this.processor = processor;
    }

    public boolean isLastExecutorShutdown() {
        return lastExecutor != null && lastExecutor.isShutdown();
    }

    public BatchResult processAll(List<Document> docs, int poolSize) {
        BatchResult result = new BatchResult();
        int effectivePool = Math.max(MIN_POOL_SIZE, Math.min(MAX_POOL_SIZE, poolSize));
        result.setAppliedPoolSize(effectivePool);

        List<Document> safeDocs = (docs == null) ? Collections.emptyList() : docs;
        ExecutorService executor = Executors.newFixedThreadPool(effectivePool);
        this.lastExecutor = executor;

        try {
            List<Future<ProcessingResult>> futures = new ArrayList<>();
            for (int i = 0; i < safeDocs.size(); i++) {
                final Document doc = safeDocs.get(i);
                Callable<ProcessingResult> task = () -> processor.process(doc);
                futures.add(executor.submit(task));
            }

            for (int i = 0; i < futures.size(); i++) {
                Document doc = safeDocs.get(i);
                String key = (doc != null && doc.id() != null && !doc.id().isBlank()) ? doc.id() : "doc#" + (i + 1);
                String docType = (doc != null) ? doc.type() : "UNKNOWN";
                try {
                    futures.get(i).get();
                    // Вариант 9: регистрация в BatchResult (в т.ч. по типам) выполняется только в основном потоке
                    result.registerSuccess(docType);
                } catch (ExecutionException e) {
                    Throwable cause = e.getCause();
                    result.registerError(key, cause != null ? cause.getMessage() : e.getMessage());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    result.registerError(key, "interrupted");
                    break;
                }
            }
        } finally {
            executor.shutdown();
            try {
                if (!executor.awaitTermination(5, TimeUnit.SECONDS)) {
                    executor.shutdownNow();
                }
            } catch (InterruptedException e) {
                executor.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }
        return result;
    }
}
