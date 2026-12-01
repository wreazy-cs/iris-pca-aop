package io.github.wreazycs.irispca.metrics;

import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Performans metriklerini toplayan sınıf.
 * PerformanceAspect her metot çağrısından sonra ölçtüğü süreyi buraya kaydeder.
 * Program sonunda buildReport metodu ile özet tablo alınır.
 */
@Component
public class MetricsCollector {

    /** Metot adı -> o metoda ait ölçümler. LinkedHashMap, metotları çağrılma sırasıyla tutar. */
    private final Map<String, MethodMetric> metrics = new LinkedHashMap<>();

    /** Bir metot çağrısının süresini ve başarılı olup olmadığını kaydeder. */
    public synchronized void record(String methodName, long elapsedNanos, boolean successful) {
        MethodMetric metric = metrics.computeIfAbsent(methodName, key -> new MethodMetric());
        metric.callCount++;
        if (!successful) {
            metric.errorCount++;
        }
        metric.totalNanos += elapsedNanos;
        metric.minNanos = Math.min(metric.minNanos, elapsedNanos);
        metric.maxNanos = Math.max(metric.maxNanos, elapsedNanos);
    }

    /** Toplanan metrikleri tablo biçiminde bir metne çevirir. */
    public synchronized String buildReport() {
        StringBuilder report = new StringBuilder();
        report.append(String.format("%-48s %6s %5s %11s %11s %11s %11s%n",
                "Metot", "Çağrı", "Hata", "Toplam ms", "Ort. ms", "En az ms", "En çok ms"));

        long totalCalls = 0;
        long totalErrors = 0;
        long totalNanos = 0;
        for (Map.Entry<String, MethodMetric> entry : metrics.entrySet()) {
            MethodMetric metric = entry.getValue();
            report.append(String.format("%-48s %6d %5d %11.3f %11.3f %11.3f %11.3f%n",
                    entry.getKey(),
                    metric.callCount,
                    metric.errorCount,
                    toMillis(metric.totalNanos),
                    toMillis(metric.totalNanos) / metric.callCount,
                    toMillis(metric.minNanos),
                    toMillis(metric.maxNanos)));
            totalCalls += metric.callCount;
            totalErrors += metric.errorCount;
            totalNanos += metric.totalNanos;
        }

        report.append(String.format("Toplam çağrı: %d, hatalı çağrı: %d, toplam süre: %.3f ms%n",
                totalCalls, totalErrors, toMillis(totalNanos)));
        return report.toString();
    }

    private double toMillis(long nanos) {
        return nanos / 1_000_000.0;
    }

    /** Tek bir metoda ait ölçüm değerleri. */
    private static class MethodMetric {
        long callCount;
        long errorCount;
        long totalNanos;
        long minNanos = Long.MAX_VALUE;
        long maxNanos;
    }
}
