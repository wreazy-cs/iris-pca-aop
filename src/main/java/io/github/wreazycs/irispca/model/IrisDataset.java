package io.github.wreazycs.irispca.model;

/**
 * Bellekteki Iris veri setini temsil eder.
 *
 * @param featureNames özellik (sütun) adları
 * @param features     ölçüm değerleri, her satır bir çiçek ve her sütun bir özelliktir
 * @param species      her satırdaki çiçeğin türü
 */
public record IrisDataset(String[] featureNames, double[][] features, String[] species) {

    /** Veri setindeki örnek (çiçek) sayısını döndürür. */
    public int sampleCount() {
        return features.length;
    }

    /** Veri setindeki özellik (sütun) sayısını döndürür. */
    public int featureCount() {
        return featureNames.length;
    }
}
