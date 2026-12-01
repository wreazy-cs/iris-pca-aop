package io.github.wreazycs.irispca.aspect;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * Servis metotlarında oluşan hataları tek bir yerden yakalayıp kaydeden aspect.
 * Servis sınıflarının içine try-catch ve log satırı yazmaya gerek kalmaz.
 */
@Aspect
@Component
@Order(2)
public class ExceptionHandlingAspect {

    private static final Logger log = LoggerFactory.getLogger(ExceptionHandlingAspect.class);

    /**
     * AfterThrowing advice: Yalnızca metot hata fırlattığında çalışır.
     * Hatanın hangi metotta, hangi türde ve hangi mesajla oluştuğunu loglar.
     * Hata yutulmaz, çağıran sınıfa iletilmeye devam eder.
     */
    @AfterThrowing(
            pointcut = "io.github.wreazycs.irispca.aspect.ServicePointcuts.serviceMethods()",
            throwing = "exception")
    public void logException(JoinPoint joinPoint, Throwable exception) {
        log.error("[HATA] {} metodunda hata oluştu. Tür: {}, mesaj: {}",
                joinPoint.getSignature().toShortString(),
                exception.getClass().getSimpleName(),
                exception.getMessage());
    }
}
