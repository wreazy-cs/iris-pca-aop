package io.github.wreazycs.irispca.aspect;

import io.github.wreazycs.irispca.model.IrisDataset;
import io.github.wreazycs.irispca.model.PcaModel;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.StringJoiner;

/**
 * İşlem adımlarını loglayan aspect.
 * Her servis metodunun başladığını ve tamamlandığını, parametre ve sonuç özetiyle birlikte kaydeder.
 */
@Aspect
@Component
@Order(3)
public class LoggingAspect {

    private static final Logger log = LoggerFactory.getLogger(LoggingAspect.class);

    /** Before advice: Metot çalışmadan hemen önce çağrılır. */
    @Before("io.github.wreazycs.irispca.aspect.ServicePointcuts.serviceMethods()")
    public void logMethodStart(JoinPoint joinPoint) {
        StringJoiner arguments = new StringJoiner(", ");
        for (Object argument : joinPoint.getArgs()) {
            arguments.add(summarize(argument));
        }
        log.info("[ADIM] {} başladı. Parametreler: {}", joinPoint.getSignature().toShortString(), arguments);
    }

    /** AfterReturning advice: Metot hatasız tamamlandığında çağrılır. */
    @AfterReturning(
            pointcut = "io.github.wreazycs.irispca.aspect.ServicePointcuts.serviceMethods()",
            returning = "result")
    public void logMethodEnd(JoinPoint joinPoint, Object result) {
        log.info("[ADIM] {} tamamlandı. Sonuç: {}", joinPoint.getSignature().toShortString(), summarize(result));
    }

    /**
     * Bir nesneyi log satırına sığacak kısa bir metne çevirir.
     * Matrislerin içeriği yerine yalnızca boyutu yazılır.
     */
    private String summarize(Object value) {
        if (value == null) {
            return "null";
        }
        if (value instanceof double[][] matrix) {
            int columnCount = (matrix.length > 0 && matrix[0] != null) ? matrix[0].length : 0;
            return "matris[" + matrix.length + "x" + columnCount + "]";
        }
        if (value instanceof double[] array) {
            return "sayı dizisi[" + array.length + "]";
        }
        if (value instanceof String[] array) {
            return "metin dizisi[" + array.length + "]";
        }
        if (value instanceof IrisDataset dataset) {
            return "veri seti[" + dataset.sampleCount() + " örnek, " + dataset.featureCount() + " özellik]";
        }
        if (value instanceof PcaModel model) {
            return "PCA modeli[" + model.componentCount() + " bileşen]";
        }
        if (value instanceof String text && text.contains(System.lineSeparator())) {
            return "metin[" + text.length() + " karakter]";
        }
        return value.toString();
    }
}
