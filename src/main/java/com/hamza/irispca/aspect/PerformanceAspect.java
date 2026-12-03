package com.hamza.irispca.aspect;

import com.hamza.irispca.metrics.PerformanceMetricsCollector;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Aspect
@Component
@Order(2)
public class PerformanceAspect {

    private static final Logger logger = LoggerFactory.getLogger(PerformanceAspect.class);
    private final PerformanceMetricsCollector metricsCollector;

    public PerformanceAspect(PerformanceMetricsCollector metricsCollector) {
        this.metricsCollector = metricsCollector;
    }

    @Around("execution(* com.hamza.irispca.service.*.*(..))")
    public Object measureExecutionTimeAndMemory(ProceedingJoinPoint joinPoint) throws Throwable {
        String methodName = joinPoint.getSignature().getDeclaringType().getSimpleName()
                + "." + joinPoint.getSignature().getName();

        Runtime runtime = Runtime.getRuntime();
        long memBefore = runtime.totalMemory() - runtime.freeMemory();
        long startNanos = System.nanoTime();

        try {
            Object result = joinPoint.proceed();
            long durationNanos = System.nanoTime() - startNanos;
            long memAfter = runtime.totalMemory() - runtime.freeMemory();
            long memDelta = memAfter - memBefore;

            metricsCollector.recordSuccess(methodName, durationNanos, memDelta);
            logger.info("[PERFORMANS] {} -> Süre: {} ms | Bellek Değişimi: {} KB",
                    methodName,
                    String.format("%.3f", durationNanos / 1_000_000.0),
                    String.format("%+.2f", memDelta / 1024.0));
            return result;
        } catch (Throwable ex) {
            long durationNanos = System.nanoTime() - startNanos;
            metricsCollector.recordError(methodName, durationNanos);
            logger.warn("[PERFORMANS] {} hata ile sonlandı ({} ms)",
                    methodName, String.format("%.3f", durationNanos / 1_000_000.0));
            throw ex;
        }
    }
}