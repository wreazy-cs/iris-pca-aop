package io.github.wreazycs.irispca.aspect;

import io.github.wreazycs.irispca.metrics.MetricsCollector;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * Metot çağrılarının süresini ölçen ve ölçümleri MetricsCollector'a kaydeden aspect.
 * Order değeri en küçük olduğu için en dışta çalışır.
 * Böylece ölçülen süreye diğer aspect'lerin harcadığı zaman da dahil olur.
 */
@Aspect
@Component
@Order(1)
public class PerformanceAspect {

    private static final Logger log = LoggerFactory.getLogger(PerformanceAspect.class);

    private final MetricsCollector metricsCollector;

    public PerformanceAspect(MetricsCollector metricsCollector) {
        this.metricsCollector = metricsCollector;
    }

    /**
     * Around advice: Metodun hem öncesinde hem sonrasında çalışır.
     * proceed() çağrısı asıl metodu çalıştırır, öncesi ve sonrası arasındaki fark süredir.
     */
    @Around("io.github.wreazycs.irispca.aspect.ServicePointcuts.serviceMethods()")
    public Object measureExecutionTime(ProceedingJoinPoint joinPoint) throws Throwable {
        String methodName = joinPoint.getSignature().toShortString();
        long start = System.nanoTime();
        boolean successful = false;
        try {
            Object result = joinPoint.proceed();
            successful = true;
            return result;
        } finally {
            // Metot hata fırlatsa bile süre ölçülür ve kaydedilir.
            long elapsedNanos = System.nanoTime() - start;
            metricsCollector.record(methodName, elapsedNanos, successful);
            log.info("[SÜRE] {} : {} ms", methodName, String.format("%.3f", elapsedNanos / 1_000_000.0));
        }
    }
}
