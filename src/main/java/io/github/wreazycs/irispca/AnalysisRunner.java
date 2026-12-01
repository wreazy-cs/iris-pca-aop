package io.github.wreazycs.irispca;

import io.github.wreazycs.irispca.exception.DataValidationException;
import io.github.wreazycs.irispca.metrics.MetricsCollector;
import io.github.wreazycs.irispca.model.IrisDataset;
import io.github.wreazycs.irispca.model.PcaModel;
import io.github.wreazycs.irispca.service.ChartService;
import io.github.wreazycs.irispca.service.IrisDataService;
import io.github.wreazycs.irispca.service.PcaService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.nio.file.Path;

/**
 * Analiz adımlarını sırayla çalıştıran sınıf.
 * Uygulama açıldığında Spring Boot run metodunu otomatik olarak çağırır.
 *
 * Not: Spring AOP, yalnızca bir sınıftan başka bir sınıfa yapılan çağrıları yakalar.
 * Bu yüzden her adım buradan ayrı ayrı çağrılır ve aspect'ler her adımı tek tek izleyebilir.
 */
@Component
public class AnalysisRunner implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(AnalysisRunner.class);

    /** Verinin indirgeneceği boyut sayısı. */
    private static final int COMPONENT_COUNT = 2;

    private final IrisDataService dataService;
    private final PcaService pcaService;
    private final ChartService chartService;
    private final MetricsCollector metricsCollector;

    public AnalysisRunner(IrisDataService dataService, PcaService pcaService,
                          ChartService chartService, MetricsCollector metricsCollector) {
        this.dataService = dataService;
        this.pcaService = pcaService;
        this.chartService = chartService;
        this.metricsCollector = metricsCollector;
    }

    @Override
    public void run(String... args) {
        try {
            runAnalysis();
            runErrorScenario();
        } catch (RuntimeException e) {
            // Hatanın ayrıntısı ExceptionHandlingAspect tarafından loglanmıştır.
            log.error("Analiz tamamlanamadı: {}", e.getMessage());
        } finally {
            log.info("===== Performans Metrikleri =====\n{}", metricsCollector.buildReport());
        }
    }

    /** Veri yükleme, ön işleme, PCA ve görselleştirme adımlarını sırayla çalıştırır. */
    private void runAnalysis() {
        // 1. Veri setinin yüklenmesi ve tanıtılması.
        IrisDataset dataset = dataService.loadDataset("iris.csv");
        log.info("===== Veri Seti Özeti =====\n{}", dataService.describe(dataset));

        // 2. Ön işleme: Özellikler aynı ölçeğe getirilir.
        double[][] standardizedData = dataService.standardize(dataset.features());

        // 3. PCA: kovaryans matrisi, özdeğer ayrışımı ve izdüşüm.
        double[][] covarianceMatrix = pcaService.computeCovarianceMatrix(standardizedData);
        PcaModel model = pcaService.computeEigenDecomposition(covarianceMatrix);
        double[][] projectedData = pcaService.project(standardizedData, model, COMPONENT_COUNT);
        log.info("===== PCA Sonuçları =====\n{}", formatResults(dataset, model, projectedData));

        // 4. Sonuçların görselleştirilmesi.
        Path scatterChart = chartService.saveScatterChart(projectedData, dataset.species(), model.explainedVarianceRatio());
        Path varianceChart = chartService.saveExplainedVarianceChart(model.explainedVarianceRatio());
        log.info("Grafikler kaydedildi: {} ve {}", scatterChart, varianceChart);
    }

    /**
     * Hata yönetimini göstermek için bilerek bozuk veri gönderir.
     * ValidationAspect veriyi reddeder, ExceptionHandlingAspect hatayı loglar ve program çökmeden devam eder.
     */
    private void runErrorScenario() {
        log.info("===== Hata Senaryosu: Eksik değer içeren veri gönderiliyor =====");
        double[][] brokenData = {
                {5.1, 3.5, 1.4, 0.2},
                {4.9, Double.NaN, 1.4, 0.2},
                {4.7, 3.2, 1.3, 0.2}
        };
        try {
            pcaService.computeCovarianceMatrix(brokenData);
        } catch (DataValidationException e) {
            log.warn("Bozuk veri reddedildi, program çalışmaya devam ediyor. Sebep: {}", e.getMessage());
        }
    }

    /** PCA sonuçlarını okunabilir bir metne çevirir. */
    private String formatResults(IrisDataset dataset, PcaModel model, double[][] projectedData) {
        StringBuilder text = new StringBuilder();

        text.append(String.format("%-8s %10s %14s %14s%n", "Bileşen", "Özdeğer", "Varyans (%)", "Kümülatif (%)"));
        double cumulative = 0;
        for (int i = 0; i < model.componentCount(); i++) {
            cumulative += model.explainedVarianceRatio()[i];
            text.append(String.format("%-8s %10.4f %14.2f %14.2f%n",
                    "PC" + (i + 1), model.eigenvalues()[i], model.explainedVarianceRatio()[i] * 100, cumulative * 100));
        }

        text.append(String.format("%nBileşen yükleri (her özelliğin bileşene katkısı):%n"));
        text.append(String.format("%-14s %10s %10s%n", "Özellik", "PC1", "PC2"));
        for (int col = 0; col < dataset.featureCount(); col++) {
            text.append(String.format("%-14s %10.4f %10.4f%n",
                    dataset.featureNames()[col], model.components()[0][col], model.components()[1][col]));
        }

        text.append(String.format("%nİlk 5 örneğin yeni koordinatları:%n"));
        text.append(String.format("%-4s %-18s %10s %10s%n", "No", "Tür", "PC1", "PC2"));
        for (int row = 0; row < 5; row++) {
            text.append(String.format("%-4d %-18s %10.4f %10.4f%n",
                    row + 1, dataset.species()[row], projectedData[row][0], projectedData[row][1]));
        }
        return text.toString();
    }
}
