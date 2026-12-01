package io.github.wreazycs.irispca.model;

/**
 * PCA hesabının sonucunu tutar. Bileşenler özdeğeri büyük olandan küçük olana doğru sıralıdır.
 *
 * @param eigenvalues            özdeğerler, her bileşenin taşıdığı varyans miktarı
 * @param components             özvektörler, components[i] dizisi i. temel bileşenin yönüdür
 * @param explainedVarianceRatio her bileşenin toplam varyansın ne kadarını açıkladığı (0 ile 1 arası)
 */
public record PcaModel(double[] eigenvalues, double[][] components, double[] explainedVarianceRatio) {

    /** Hesaplanan temel bileşen sayısını döndürür. */
    public int componentCount() {
        return eigenvalues.length;
    }
}
