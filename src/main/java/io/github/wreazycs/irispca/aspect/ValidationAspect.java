package io.github.wreazycs.irispca.aspect;

import io.github.wreazycs.irispca.exception.DataValidationException;
import io.github.wreazycs.irispca.model.IrisDataset;
import io.github.wreazycs.irispca.model.PcaModel;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * Servis metotlarına gelen verileri, metot çalışmadan önce kontrol eden aspect.
 * Veri kurallara uymuyorsa DataValidationException fırlatılır ve metot hiç çalışmaz.
 */
@Aspect
@Component
@Order(4)
public class ValidationAspect {

    private static final Logger log = LoggerFactory.getLogger(ValidationAspect.class);

    /**
     * Before advice: Metodun parametrelerini tek tek inceler.
     * Parametre bir matris veya veri seti ise içeriği doğrulanır.
     */
    @Before("io.github.wreazycs.irispca.aspect.ServicePointcuts.serviceMethods()")
    public void validateArguments(JoinPoint joinPoint) {
        String methodName = joinPoint.getSignature().toShortString();
        for (Object argument : joinPoint.getArgs()) {
            if (argument == null) {
                throw new DataValidationException(methodName + " metoduna boş (null) parametre gönderildi.");
            }
            if (argument instanceof double[][] matrix) {
                validateMatrix(matrix);
                log.info("[DOĞRULAMA] {} : matris geçerli ({}x{}).", methodName, matrix.length, matrix[0].length);
            }
            if (argument instanceof IrisDataset dataset) {
                validateMatrix(dataset.features());
                if (dataset.species().length != dataset.sampleCount()) {
                    throw new DataValidationException("Tür sayısı ile örnek sayısı eşleşmiyor.");
                }
                log.info("[DOĞRULAMA] {} : veri seti geçerli ({} örnek).", methodName, dataset.sampleCount());
            }
        }
    }

    /**
     * Yalnızca PcaService.project metodu için çalışır.
     * İstenen bileşen sayısının 1 ile toplam bileşen sayısı arasında olduğunu kontrol eder.
     */
    @Before("execution(* io.github.wreazycs.irispca.service.PcaService.project(..)) && args(data, model, componentCount)")
    public void validateComponentCount(double[][] data, PcaModel model, int componentCount) {
        if (componentCount < 1 || componentCount > model.componentCount()) {
            throw new DataValidationException("Bileşen sayısı 1 ile " + model.componentCount()
                    + " arasında olmalıdır, gelen değer: " + componentCount);
        }
    }

    /** Matrisin boş olmadığını, satırlarının eşit uzunlukta olduğunu ve geçersiz sayı içermediğini kontrol eder. */
    private void validateMatrix(double[][] matrix) {
        if (matrix.length < 2) {
            throw new DataValidationException("Veri en az 2 satır içermelidir, satır sayısı: " + matrix.length);
        }
        if (matrix[0] == null || matrix[0].length == 0) {
            throw new DataValidationException("Veride hiç sütun yok.");
        }
        int columnCount = matrix[0].length;
        for (int row = 0; row < matrix.length; row++) {
            if (matrix[row] == null || matrix[row].length != columnCount) {
                throw new DataValidationException((row + 1) + ". satırın sütun sayısı diğer satırlardan farklı.");
            }
            for (int col = 0; col < columnCount; col++) {
                double value = matrix[row][col];
                if (Double.isNaN(value) || Double.isInfinite(value)) {
                    throw new DataValidationException((row + 1) + ". satır, " + (col + 1)
                            + ". sütunda geçersiz değer var: " + value);
                }
            }
        }
    }
}
