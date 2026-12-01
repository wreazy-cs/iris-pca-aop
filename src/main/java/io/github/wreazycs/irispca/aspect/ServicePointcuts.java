package io.github.wreazycs.irispca.aspect;

import org.aspectj.lang.annotation.Pointcut;

/**
 * Aspect'lerin hangi metotları izleyeceğini tanımlayan ortak pointcut sınıfı.
 * Pointcut tek yerde tanımlandığı için tüm aspect'ler aynı metot kümesini izler.
 */
public class ServicePointcuts {

    /** service paketindeki tüm sınıfların tüm public metotlarını seçer. */
    @Pointcut("execution(public * io.github.wreazycs.irispca.service..*(..))")
    public void serviceMethods() {
    }
}
