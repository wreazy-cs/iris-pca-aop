package io.github.wreazycs.irispca;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Programın başlangıç noktası.
 * Spring Boot uygulamayı başlatır, sınıfları (servisler ve aspect'ler) bulur
 * ve ardından AnalysisRunner sınıfındaki run metodunu çalıştırır.
 */
@SpringBootApplication
public class IrisPcaApplication {

    public static void main(String[] args) {
        SpringApplication.run(IrisPcaApplication.class, args);
    }
}
