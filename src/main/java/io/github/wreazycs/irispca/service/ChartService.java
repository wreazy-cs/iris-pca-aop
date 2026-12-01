package io.github.wreazycs.irispca.service;

import org.knowm.xchart.BitmapEncoder;
import org.knowm.xchart.BitmapEncoder.BitmapFormat;
import org.knowm.xchart.CategoryChart;
import org.knowm.xchart.CategoryChartBuilder;
import org.knowm.xchart.XYChart;
import org.knowm.xchart.XYChartBuilder;
import org.knowm.xchart.XYSeries.XYSeriesRenderStyle;
import org.knowm.xchart.internal.chartpart.Chart;
import org.knowm.xchart.style.Styler.LegendPosition;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * PCA sonuçlarını grafik olarak kaydeden servis.
 * Grafikler XChart kütüphanesi ile çizilir ve output klasörüne PNG olarak yazılır.
 */
@Service
public class ChartService {

    private static final Path OUTPUT_DIRECTORY = Path.of("output");

    /**
     * İlk iki temel bileşene göre saçılım grafiği çizer.
     * Her nokta bir çiçektir, her tür ayrı bir renkle gösterilir.
     */
    public Path saveScatterChart(double[][] projectedData, String[] species, double[] explainedVarianceRatio) {
        XYChart chart = new XYChartBuilder()
                .width(900).height(600)
                .title("Iris Veri Seti - PCA Sonucu")
                .xAxisTitle(String.format("PC1 (%%%.1f)", explainedVarianceRatio[0] * 100))
                .yAxisTitle(String.format("PC2 (%%%.1f)", explainedVarianceRatio[1] * 100))
                .build();
        chart.getStyler().setDefaultSeriesRenderStyle(XYSeriesRenderStyle.Scatter);
        chart.getStyler().setMarkerSize(9);
        chart.getStyler().setLegendPosition(LegendPosition.InsideNE);

        // Noktaları türlerine göre grupla: tür adı -> o türe ait satır numaraları.
        Map<String, List<Integer>> rowsBySpecies = new LinkedHashMap<>();
        for (int row = 0; row < species.length; row++) {
            rowsBySpecies.computeIfAbsent(species[row], key -> new ArrayList<>()).add(row);
        }

        // Her tür için ayrı bir seri ekle.
        for (Map.Entry<String, List<Integer>> entry : rowsBySpecies.entrySet()) {
            List<Integer> rows = entry.getValue();
            double[] x = new double[rows.size()];
            double[] y = new double[rows.size()];
            for (int i = 0; i < rows.size(); i++) {
                x[i] = projectedData[rows.get(i)][0];
                y[i] = projectedData[rows.get(i)][1];
            }
            chart.addSeries(entry.getKey(), x, y);
        }

        return save(chart, "pca-scatter");
    }

    /**
     * Her temel bileşenin açıkladığı varyans yüzdesini sütun grafiği olarak çizer.
     */
    public Path saveExplainedVarianceChart(double[] explainedVarianceRatio) {
        CategoryChart chart = new CategoryChartBuilder()
                .width(900).height(600)
                .title("Bileşenlerin Açıkladığı Varyans")
                .xAxisTitle("Temel bileşen")
                .yAxisTitle("Açıklanan varyans (%)")
                .build();
        chart.getStyler().setLegendVisible(false);
        chart.getStyler().setYAxisMin(0.0);
        chart.getStyler().setYAxisMax(100.0);

        List<String> names = new ArrayList<>();
        List<Double> percentages = new ArrayList<>();
        for (int i = 0; i < explainedVarianceRatio.length; i++) {
            names.add("PC" + (i + 1));
            percentages.add(explainedVarianceRatio[i] * 100);
        }
        chart.addSeries("Açıklanan varyans", names, percentages);

        return save(chart, "explained-variance");
    }

    /** Grafiği output klasörüne PNG dosyası olarak kaydeder ve dosya yolunu döndürür. */
    private Path save(Chart<?, ?> chart, String fileName) {
        try {
            Files.createDirectories(OUTPUT_DIRECTORY);
            Path target = OUTPUT_DIRECTORY.resolve(fileName + ".png");
            BitmapEncoder.saveBitmap(chart, target.toString(), BitmapFormat.PNG);
            return target;
        } catch (IOException e) {
            throw new UncheckedIOException("Grafik kaydedilemedi: " + fileName, e);
        }
    }
}
