package io.github.wreazycs.irispca.service;

import io.github.wreazycs.irispca.exception.DataValidationException;
import io.github.wreazycs.irispca.model.IrisDataset;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Iris veri setinin yüklenmesi, tanıtılması ve ön işlenmesinden sorumlu servis.
 * Bu sınıfta loglama veya süre ölçümü yoktur, bu işleri aspect sınıfları yapar.
 */
@Service
public class IrisDataService {

    /** CSV dosyasındaki sayısal sütun sayısı. Son sütun tür adıdır. */
    private static final int FEATURE_COUNT = 4;

    /**
     * Kaynak klasöründeki CSV dosyasını okur ve veri setini oluşturur.
     * İlk satır başlık satırıdır, boş satırlar atlanır.
     */
    public IrisDataset loadDataset(String resourceName) {
        InputStream stream = getClass().getClassLoader().getResourceAsStream(resourceName);
        if (stream == null) {
            throw new DataValidationException("Veri dosyası bulunamadı: " + resourceName);
        }

        List<double[]> rows = new ArrayList<>();
        List<String> species = new ArrayList<>();
        String[] featureNames;

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            String header = reader.readLine();
            if (header == null) {
                throw new DataValidationException("Veri dosyası boş: " + resourceName);
            }
            // Başlıktaki ilk dört sütun özellik adlarıdır.
            featureNames = Arrays.copyOf(header.split(","), FEATURE_COUNT);

            String line;
            int lineNumber = 1;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.isBlank()) {
                    continue;
                }
                String[] parts = line.split(",");
                if (parts.length != FEATURE_COUNT + 1) {
                    throw new DataValidationException(lineNumber + ". satırda " + (FEATURE_COUNT + 1)
                            + " sütun bekleniyordu, " + parts.length + " sütun bulundu.");
                }
                rows.add(parseValues(parts, lineNumber));
                species.add(parts[FEATURE_COUNT].trim());
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Veri dosyası okunamadı: " + resourceName, e);
        }

        return new IrisDataset(featureNames, rows.toArray(new double[0][]), species.toArray(new String[0]));
    }

    /**
     * Veri setinin hangi verileri kapsadığını anlatan bir özet metni hazırlar.
     * Örnek sayısı, tür dağılımı ve her özelliğin temel istatistikleri yer alır.
     */
    public String describe(IrisDataset dataset) {
        StringBuilder text = new StringBuilder();
        text.append(String.format("Örnek sayısı: %d, özellik sayısı: %d%n",
                dataset.sampleCount(), dataset.featureCount()));

        // Her türden kaç örnek olduğunu say.
        Map<String, Integer> speciesCounts = new LinkedHashMap<>();
        for (String name : dataset.species()) {
            speciesCounts.merge(name, 1, Integer::sum);
        }
        text.append("Tür dağılımı: ").append(speciesCounts).append(System.lineSeparator());

        text.append(String.format("%-14s %8s %8s %8s %8s%n", "Özellik (cm)", "En az", "En çok", "Ortalama", "Std"));
        double[] means = columnMeans(dataset.features());
        double[] deviations = columnStandardDeviations(dataset.features(), means);
        for (int col = 0; col < dataset.featureCount(); col++) {
            double min = Double.MAX_VALUE;
            double max = -Double.MAX_VALUE;
            for (double[] row : dataset.features()) {
                min = Math.min(min, row[col]);
                max = Math.max(max, row[col]);
            }
            text.append(String.format("%-14s %8.2f %8.2f %8.2f %8.2f%n",
                    dataset.featureNames()[col], min, max, means[col], deviations[col]));
        }
        return text.toString();
    }

    /**
     * Ön işleme adımı: Her sütunu ortalaması 0 ve standart sapması 1 olacak şekilde ölçekler.
     * Böylece büyük sayılara sahip özellikler PCA sonucunu tek başına belirlemez.
     * Formül: z = (x - ortalama) / standart sapma
     */
    public double[][] standardize(double[][] data) {
        double[] means = columnMeans(data);
        double[] deviations = columnStandardDeviations(data, means);

        double[][] result = new double[data.length][data[0].length];
        for (int row = 0; row < data.length; row++) {
            for (int col = 0; col < data[0].length; col++) {
                if (deviations[col] == 0) {
                    throw new DataValidationException((col + 1) + ". sütundaki tüm değerler aynı, standartlaştırma yapılamaz.");
                }
                result[row][col] = (data[row][col] - means[col]) / deviations[col];
            }
        }
        return result;
    }

    /** Bir satırdaki sayısal değerleri double dizisine çevirir. */
    private double[] parseValues(String[] parts, int lineNumber) {
        double[] values = new double[FEATURE_COUNT];
        for (int i = 0; i < FEATURE_COUNT; i++) {
            try {
                values[i] = Double.parseDouble(parts[i].trim());
            } catch (NumberFormatException e) {
                throw new DataValidationException(lineNumber + ". satırda sayı olmayan değer var: " + parts[i]);
            }
        }
        return values;
    }

    /** Her sütunun ortalamasını hesaplar. */
    private double[] columnMeans(double[][] data) {
        double[] means = new double[data[0].length];
        for (double[] row : data) {
            for (int col = 0; col < row.length; col++) {
                means[col] += row[col];
            }
        }
        for (int col = 0; col < means.length; col++) {
            means[col] /= data.length;
        }
        return means;
    }

    /** Her sütunun örneklem standart sapmasını hesaplar (n - 1'e bölünür). */
    private double[] columnStandardDeviations(double[][] data, double[] means) {
        double[] deviations = new double[means.length];
        for (double[] row : data) {
            for (int col = 0; col < row.length; col++) {
                double difference = row[col] - means[col];
                deviations[col] += difference * difference;
            }
        }
        for (int col = 0; col < deviations.length; col++) {
            deviations[col] = Math.sqrt(deviations[col] / (data.length - 1));
        }
        return deviations;
    }
}
