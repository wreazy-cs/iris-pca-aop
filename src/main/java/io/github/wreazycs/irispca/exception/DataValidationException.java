package io.github.wreazycs.irispca.exception;

/**
 * Veri beklenen kurallara uymadığında fırlatılan hata sınıfı.
 * Örnek: boş veri, eksik sütun veya sayı olmayan bir değer.
 */
public class DataValidationException extends RuntimeException {

    public DataValidationException(String message) {
        super(message);
    }
}
