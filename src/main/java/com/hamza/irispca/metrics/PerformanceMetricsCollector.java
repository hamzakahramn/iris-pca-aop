package com.hamza.irispca.metrics;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Component
public class PerformanceMetricsCollector {

    public static class MethodMetric {
        private int callCount = 0;
        private int errorCount = 0;
        private long totalTimeNanos = 0;
        private long minTimeNanos = Long.MAX_VALUE;
        private long maxTimeNanos = Long.MIN_VALUE;
        private long lastMemoryDeltaBytes = 0;

        public synchronized void recordSuccess(long durationNanos, long memoryDeltaBytes) {
            callCount++;
            totalTimeNanos += durationNanos;
            minTimeNanos = Math.min(minTimeNanos, durationNanos);
            maxTimeNanos = Math.max(maxTimeNanos, durationNanos);
            lastMemoryDeltaBytes = memoryDeltaBytes;
        }

        public synchronized void recordError(long durationNanos) {
            callCount++;
            errorCount++;
            totalTimeNanos += durationNanos;
        }

        public int getCallCount() { return callCount; }
        public int getErrorCount() { return errorCount; }
        public double getAvgTimeMs() { return callCount == 0 ? 0 : (totalTimeNanos / 1_000_000.0) / callCount; }
        public double getTotalTimeMs() { return totalTimeNanos / 1_000_000.0; }
        public double getMinTimeMs() { return minTimeNanos == Long.MAX_VALUE ? 0 : minTimeNanos / 1_000_000.0; }
        public double getMaxTimeMs() { return maxTimeNanos == Long.MIN_VALUE ? 0 : maxTimeNanos / 1_000_000.0; }
        public double getLastMemoryDeltaKb() { return lastMemoryDeltaBytes / 1024.0; }
    }

    private final Map<String, MethodMetric> metrics = new ConcurrentHashMap<>();
    private final AtomicInteger totalErrors = new AtomicInteger(0);

    public void recordSuccess(String methodName, long durationNanos, long memoryDeltaBytes) {
        metrics.computeIfAbsent(methodName, k -> new MethodMetric())
                .recordSuccess(durationNanos, memoryDeltaBytes);
    }

    public void recordError(String methodName, long durationNanos) {
        totalErrors.incrementAndGet();
        metrics.computeIfAbsent(methodName, k -> new MethodMetric())
                .recordError(durationNanos);
    }

    public void printReport() {
        System.out.println("\n==================== AOP PERFORMANS METRİK RAPORU ====================");
        System.out.printf("%-35s | %-5s | %-5s | %-10s | %-10s | %-11s%n",
                "Metot Adı", "Çağrı", "Hata", "Ort (ms)", "Toplam(ms)", "Bellek (KB)");
        System.out.println("----------------------------------------------------------------------");
        metrics.forEach((method, m) -> System.out.printf(
                "%-35s | %-5d | %-5d | %-10.3f | %-10.3f | %+10.2f%n",
                method, m.getCallCount(), m.getErrorCount(),
                m.getAvgTimeMs(), m.getTotalTimeMs(), m.getLastMemoryDeltaKb()));
        System.out.println("----------------------------------------------------------------------");
        System.out.printf("Toplam Yakalanan Hata Sayısı: %d%n", totalErrors.get());
        System.out.println("======================================================================\n");
    }
}
