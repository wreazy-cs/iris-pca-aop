package io.github.wreazycs.irispca.service;

import io.github.wreazycs.irispca.model.PcaModel;
import org.apache.commons.math3.linear.Array2DRowRealMatrix;
import org.apache.commons.math3.linear.EigenDecomposition;
import org.apache.commons.math3.linear.RealMatrix;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Comparator;

/**
 * Temel Bileşenler Analizi (PCA) adımlarını gerçekleştiren servis.
 * Adımlar: kovaryans matrisi, özdeğer ayrışımı ve verinin yeni eksenlere izdüşümü.
 * Matris işlemleri için Apache Commons Math kütüphanesi kullanılır.
 */
@Service
public class PcaService {

    /**
     * Standartlaştırılmış verinin kovaryans matrisini hesaplar.
     * Veri önceden standartlaştırıldığı için sütun ortalamaları 0'dır.
     * Formül: C = (Z^T * Z) / (n - 1)
     */
    public double[][] computeCovarianceMatrix(double[][] standardizedData) {
        RealMatrix z = new Array2DRowRealMatrix(standardizedData);
        int sampleCount = standardizedData.length;
        RealMatrix covariance = z.transpose().multiply(z).scalarMultiply(1.0 / (sampleCount - 1));
        return covariance.getData();
    }

    /**
     * Kovaryans matrisinin özdeğer ve özvektörlerini bulur.
     * Özvektörler verinin en çok değiştiği yönleri, özdeğerler ise bu yönlerdeki varyansı gösterir.
     * Sonuç, özdeğeri en büyük olan bileşen başta olacak şekilde sıralanır.
     */
    public PcaModel computeEigenDecomposition(double[][] covarianceMatrix) {
        EigenDecomposition decomposition = new EigenDecomposition(new Array2DRowRealMatrix(covarianceMatrix));
        double[] rawEigenvalues = decomposition.getRealEigenvalues();
        int size = rawEigenvalues.length;

        // Bileşenlerin sırasını özdeğere göre büyükten küçüğe belirle.
        Integer[] order = new Integer[size];
        for (int i = 0; i < size; i++) {
            order[i] = i;
        }
        Arrays.sort(order, Comparator.comparingDouble((Integer i) -> rawEigenvalues[i]).reversed());

        double[] eigenvalues = new double[size];
        double[][] components = new double[size][];
        double totalVariance = 0;
        for (int i = 0; i < size; i++) {
            eigenvalues[i] = rawEigenvalues[order[i]];
            components[i] = fixSign(decomposition.getEigenvector(order[i]).toArray());
            totalVariance += eigenvalues[i];
        }

        // Açıklanan varyans oranı: bileşenin özdeğeri / tüm özdeğerlerin toplamı.
        double[] explainedVarianceRatio = new double[size];
        for (int i = 0; i < size; i++) {
            explainedVarianceRatio[i] = eigenvalues[i] / totalVariance;
        }

        return new PcaModel(eigenvalues, components, explainedVarianceRatio);
    }

    /**
     * Veriyi ilk componentCount adet temel bileşen üzerine izdüşürür.
     * Her örneğin yeni koordinatı, örnek ile özvektörün iç çarpımıdır.
     * Sonuç matrisi örnek sayısı x componentCount boyutundadır.
     */
    public double[][] project(double[][] standardizedData, PcaModel model, int componentCount) {
        double[][] projected = new double[standardizedData.length][componentCount];
        for (int row = 0; row < standardizedData.length; row++) {
            for (int component = 0; component < componentCount; component++) {
                double sum = 0;
                for (int col = 0; col < standardizedData[row].length; col++) {
                    sum += standardizedData[row][col] * model.components()[component][col];
                }
                projected[row][component] = sum;
            }
        }
        return projected;
    }

    /**
     * Özvektörün yönü matematiksel olarak iki işaretli de olabilir (v ve -v aynı ekseni gösterir).
     * Sonuçların her çalıştırmada aynı çıkması için mutlak değeri en büyük eleman pozitif yapılır.
     */
    private double[] fixSign(double[] vector) {
        int largestIndex = 0;
        for (int i = 1; i < vector.length; i++) {
            if (Math.abs(vector[i]) > Math.abs(vector[largestIndex])) {
                largestIndex = i;
            }
        }
        if (vector[largestIndex] < 0) {
            for (int i = 0; i < vector.length; i++) {
                vector[i] = -vector[i];
            }
        }
        return vector;
    }
}
