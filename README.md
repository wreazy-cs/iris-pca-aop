# Iris Veri Seti Üzerinde PCA ve AOP ile İzleme

Bu proje, makine öğrenmesinde sık kullanılan **Iris veri seti** üzerinde **Temel Bileşenler Analizi (PCA)** uygular. Analiz süreci **Aspect Oriented Programming (AOP)** yaklaşımıyla izlenir: metot süreleri ölçülür, veriler doğrulanır, işlem adımları loglanır, hatalar yakalanır ve performans metrikleri toplanır.

Projenin temel fikri şudur: PCA hesabını yapan sınıfların içinde tek satır loglama veya süre ölçme kodu yoktur. Bu işlerin tamamı ayrı aspect sınıflarında toplanmıştır.

## İçindekiler

- [Özellikler](#özellikler)
- [Kullanılan Teknolojiler](#kullanılan-teknolojiler)
- [Proje Yapısı](#proje-yapısı)
- [Kurulum ve Çalıştırma](#kurulum-ve-çalıştırma)
- [Iris Veri Seti](#iris-veri-seti)
- [PCA Uygulaması](#pca-uygulaması)
- [Sonuçlar ve Grafikler](#sonuçlar-ve-grafikler)
- [AOP Yapısı](#aop-yapısı)
- [Örnek Çıktı](#örnek-çıktı)
- [Kaynaklar](#kaynaklar)

## Özellikler

**Iris veri seti işlemleri**

- Veri setinin CSV dosyasından yüklenmesi ve ön işlenmesi (standartlaştırma)
- Veri setinin içeriğini anlatan özet tablo (örnek sayısı, tür dağılımı, temel istatistikler)
- PCA adımlarının elle uygulanması (kovaryans matrisi, özdeğer ayrışımı, izdüşüm)
- Sonuçların iki grafik ile görselleştirilmesi

**AOP ile gerçekleştirilen işlemler**

- Metot çağrılarının süresinin ölçülmesi
- Veri doğrulama kontrolleri
- İşlem adımlarının loglanması
- Hata yönetimi
- Performans metriklerinin toplanması

## Kullanılan Teknolojiler

| Teknoloji | Sürüm | Kullanım amacı |
|---|---|---|
| Java | 21+ | Programlama dili |
| Spring Boot | 4.1.3 | Uygulama çatısı ve loglama altyapısı |
| Spring AOP (AspectJ anotasyonları) | Spring Boot ile gelir | Aspect sınıfları |
| Apache Commons Math | 3.6.1 | Matris çarpımı ve özdeğer ayrışımı |
| XChart | 3.8.8 | Grafik çizimi |
| Maven | 3.9 (wrapper ile gelir) | Derleme ve bağımlılık yönetimi |

## Proje Yapısı

```
iris-pca-aop
├── pom.xml
├── docs/                               README'de kullanılan grafikler
└── src/main
    ├── resources
    │   ├── application.properties      Log ayarları
    │   └── iris.csv                    Iris veri seti
    └── java/io/github/wreazycs/irispca
        ├── IrisPcaApplication.java     Programın başlangıç noktası
        ├── AnalysisRunner.java         Analiz adımlarını sırayla çalıştırır
        ├── model
        │   ├── IrisDataset.java        Veri setini tutar
        │   └── PcaModel.java           PCA sonucunu tutar
        ├── service
        │   ├── IrisDataService.java    Veri yükleme, özet ve standartlaştırma
        │   ├── PcaService.java         PCA hesapları
        │   └── ChartService.java       Grafiklerin çizilmesi
        ├── aspect
        │   ├── ServicePointcuts.java   İzlenecek metotların tanımı
        │   ├── PerformanceAspect.java  Süre ölçümü
        │   ├── ExceptionHandlingAspect.java  Hata yönetimi
        │   ├── LoggingAspect.java      Adım loglama
        │   └── ValidationAspect.java   Veri doğrulama
        ├── metrics
        │   └── MetricsCollector.java   Performans metriklerinin toplanması
        └── exception
            └── DataValidationException.java
```

## Kurulum ve Çalıştırma

**Gereksinim:** JDK 21 veya üzeri. Maven kurmaya gerek yoktur, proje ile birlikte gelen Maven wrapper kullanılır.

```bash
git clone https://github.com/wreazy-cs/iris-pca-aop.git
cd iris-pca-aop
```

Windows:

```bash
mvnw.cmd spring-boot:run
```

Linux ve macOS:

```bash
./mvnw spring-boot:run
```

Proje IntelliJ IDEA ile açılıp `IrisPcaApplication` sınıfındaki `main` metodu çalıştırılarak da başlatılabilir.

Program çalıştığında şu dosyalar oluşur:

| Dosya | İçerik |
|---|---|
| `output/pca-scatter.png` | İlk iki temel bileşene göre saçılım grafiği |
| `output/explained-variance.png` | Bileşenlerin açıkladığı varyans grafiği |
| `logs/iris-pca.log` | Tüm adımların log kaydı |

## Iris Veri Seti

Iris veri seti, Ronald Fisher tarafından 1936 yılında yayımlanmıştır. Üç farklı süsen çiçeği türüne ait **150 örnek** içerir. Her tür için 50 örnek vardır. Her çiçek için santimetre cinsinden dört ölçüm bulunur.

| Özellik | Açıklama | En az | En çok | Ortalama | Std. sapma |
|---|---|---|---|---|---|
| `sepal_length` | Çanak yaprak uzunluğu | 4,30 | 7,90 | 5,84 | 0,83 |
| `sepal_width` | Çanak yaprak genişliği | 2,00 | 4,40 | 3,05 | 0,43 |
| `petal_length` | Taç yaprak uzunluğu | 1,00 | 6,90 | 3,76 | 1,76 |
| `petal_width` | Taç yaprak genişliği | 0,10 | 2,50 | 1,20 | 0,76 |

Türler: `Iris-setosa`, `Iris-versicolor`, `Iris-virginica`.

Veri, UCI Machine Learning Repository üzerinden alınmış ve başlık satırı eklenerek `src/main/resources/iris.csv` dosyasına kaydedilmiştir. Program bu tabloyu çalışma sırasında kendisi hesaplayıp loga yazar.

## PCA Uygulaması

PCA, çok sütunlu bir veriyi, bilginin büyük kısmını koruyarak daha az sütuna indirger. Bu projede dört özellik iki temel bileşene indirgenir. Böylece 150 çiçek iki boyutlu bir grafikte gösterilebilir.

Hazır bir PCA fonksiyonu çağrılmamış, adımlar tek tek kodlanmıştır. Yalnızca matris çarpımı ve özdeğer ayrışımı için Apache Commons Math kullanılmıştır.

| Adım | Metot | Yapılan işlem |
|---|---|---|
| 1 | `IrisDataService.standardize` | Her sütun, ortalaması 0 ve standart sapması 1 olacak şekilde ölçeklenir: `z = (x - ortalama) / std` |
| 2 | `PcaService.computeCovarianceMatrix` | Kovaryans matrisi hesaplanır: `C = (Zᵀ · Z) / (n - 1)` |
| 3 | `PcaService.computeEigenDecomposition` | Kovaryans matrisinin özdeğerleri ve özvektörleri bulunur, büyükten küçüğe sıralanır |
| 4 | `PcaService.project` | Veri, ilk iki özvektör üzerine izdüşürülür: `Y = Z · W` |

Standartlaştırma yapılmasının sebebi, taç yaprak uzunluğu gibi geniş aralıklı özelliklerin sonucu tek başına belirlemesini önlemektir.

## Sonuçlar ve Grafikler

| Bileşen | Özdeğer | Açıklanan varyans | Kümülatif |
|---|---|---|---|
| PC1 | 2,9108 | %72,77 | %72,77 |
| PC2 | 0,9212 | %23,03 | %95,80 |
| PC3 | 0,1474 | %3,68 | %99,48 |
| PC4 | 0,0206 | %0,52 | %100,00 |

İlk iki bileşen, toplam varyansın **%95,80**'ini açıklamaktadır. Yani dört sütun iki sütuna indirildiğinde bilginin yalnızca yaklaşık %4'ü kaybedilir.

![PCA saçılım grafiği](docs/pca-scatter.png)

Saçılım grafiğinde `Iris-setosa` türü diğerlerinden tamamen ayrılmıştır. `Iris-versicolor` ve `Iris-virginica` türleri birbirine yakındır ve sınırda az miktarda karışmaktadır.

![Açıklanan varyans grafiği](docs/explained-variance.png)

**Bileşen yükleri**

| Özellik | PC1 | PC2 |
|---|---|---|
| `sepal_length` | 0,5224 | 0,3723 |
| `sepal_width` | -0,2634 | 0,9256 |
| `petal_length` | 0,5813 | 0,0211 |
| `petal_width` | 0,5656 | 0,0654 |

PC1 üzerinde en büyük katkı taç yaprak ölçülerinden gelir. PC2 ise büyük ölçüde çanak yaprak genişliğini temsil eder.

## AOP Yapısı

AOP'de loglama ve süre ölçme gibi birçok sınıfı ilgilendiren işler, asıl iş kodundan ayrılarak **aspect** adı verilen sınıflara yazılır. Bu projede kullanılan temel kavramlar şunlardır:

- **Aspect:** Ortak işi içeren sınıf. Örnek: `LoggingAspect`.
- **Pointcut:** Aspect'in hangi metotlarda çalışacağını belirten ifade.
- **Advice:** Aspect içinde, metodun öncesinde veya sonrasında çalışan metot.
- **Join point:** Aspect'in araya girdiği nokta, yani izlenen metot çağrısı.

Tüm aspect'ler `ServicePointcuts` sınıfında tanımlanan aynı pointcut'ı kullanır:

```java
@Pointcut("execution(public * io.github.wreazycs.irispca.service..*(..))")
public void serviceMethods() {
}
```

Bu ifade, `service` paketindeki bütün public metotları seçer.

| Aspect | Advice türü | Görevi | Sıra |
|---|---|---|---|
| `PerformanceAspect` | `@Around` | Metodun süresini ölçer ve `MetricsCollector` sınıfına kaydeder | 1 |
| `ExceptionHandlingAspect` | `@AfterThrowing` | Oluşan hatayı metot adı, türü ve mesajıyla birlikte loglar | 2 |
| `LoggingAspect` | `@Before`, `@AfterReturning` | Adımın başladığını ve tamamlandığını loglar | 3 |
| `ValidationAspect` | `@Before` | Parametreleri kontrol eder, veri geçersizse metodu çalıştırmaz | 4 |

Aspect'lerin çalışma sırası `@Order` anotasyonu ile belirlenmiştir. Sırası küçük olan aspect daha dışta çalışır:

```
AnalysisRunner
   └─> PerformanceAspect          (süre ölçümü başlar)
         └─> ExceptionHandlingAspect
               └─> LoggingAspect  ("başladı" kaydı)
                     └─> ValidationAspect  (veri kontrolü)
                           └─> Servis metodu
```

**Veri doğrulama kontrolleri**

- Parametrenin boş (`null`) olmaması
- Matrisin en az iki satır içermesi
- Bütün satırların eşit sayıda sütuna sahip olması
- Değerlerin `NaN` veya sonsuz olmaması
- Tür sayısının örnek sayısına eşit olması
- İstenen bileşen sayısının geçerli aralıkta olması

**Hata yönetimi**

Program, hata yönetimini göstermek için analiz bittikten sonra bilerek eksik değer (`NaN`) içeren bir veri gönderir. `ValidationAspect` bu veriyi reddeder, `ExceptionHandlingAspect` hatayı loglar ve program çökmeden çalışmaya devam eder. Hatalı çağrı performans tablosunda da `Hata` sütununda görünür.

**Not:** Spring AOP vekil (proxy) nesnelerle çalışır ve yalnızca bir sınıftan diğerine yapılan çağrıları yakalar. Bu yüzden PCA adımları tek bir metot içinde birleştirilmemiş, `AnalysisRunner` sınıfından ayrı ayrı çağrılmıştır.

## Örnek Çıktı

Bir PCA adımının log kaydı:

```
23:24:11.754 INFO  LoggingAspect            : [ADIM] PcaService.computeCovarianceMatrix(..) başladı. Parametreler: matris[150x4]
23:24:11.754 INFO  ValidationAspect         : [DOĞRULAMA] PcaService.computeCovarianceMatrix(..) : matris geçerli (150x4).
23:24:11.765 INFO  LoggingAspect            : [ADIM] PcaService.computeCovarianceMatrix(..) tamamlandı. Sonuç: matris[4x4]
23:24:11.766 INFO  PerformanceAspect        : [SÜRE] PcaService.computeCovarianceMatrix(..) : 11,266 ms
```

Hata senaryosunun log kaydı:

```
23:24:12.093 INFO  AnalysisRunner           : ===== Hata Senaryosu: Eksik değer içeren veri gönderiliyor =====
23:24:12.093 INFO  LoggingAspect            : [ADIM] PcaService.computeCovarianceMatrix(..) başladı. Parametreler: matris[3x4]
23:24:12.094 ERROR ExceptionHandlingAspect  : [HATA] PcaService.computeCovarianceMatrix(..) metodunda hata oluştu. Tür: DataValidationException, mesaj: 2. satır, 2. sütunda geçersiz değer var: NaN
23:24:12.095 INFO  PerformanceAspect        : [SÜRE] PcaService.computeCovarianceMatrix(..) : 1,791 ms
23:24:12.095 WARN  AnalysisRunner           : Bozuk veri reddedildi, program çalışmaya devam ediyor. Sebep: 2. satır, 2. sütunda geçersiz değer var: NaN
```

Program sonunda yazdırılan performans metrikleri:

```
Metot                                             Çağrı  Hata   Toplam ms     Ort. ms    En az ms   En çok ms
IrisDataService.loadDataset(..)                       1     0       4,627       4,627       4,627       4,627
IrisDataService.describe(..)                          1     0       1,654       1,654       1,654       1,654
IrisDataService.standardize(..)                       1     0       0,348       0,348       0,348       0,348
PcaService.computeCovarianceMatrix(..)                2     1      13,057       6,529       1,791      11,266
PcaService.computeEigenDecomposition(..)              1     0       6,657       6,657       6,657       6,657
PcaService.project(..)                                1     0       5,021       5,021       5,021       5,021
ChartService.saveScatterChart(..)                     1     0     282,075     282,075     282,075     282,075
ChartService.saveExplainedVarianceChart(..)           1     0      30,849      30,849      30,849      30,849
Toplam çağrı: 9, hatalı çağrı: 1, toplam süre: 344,288 ms
```

Süreler bilgisayara ve çalıştırmaya göre değişir. En uzun süren adım grafik çizimidir, PCA hesaplarının her biri birkaç milisaniye sürer.

## Kaynaklar

- Fisher, R. A. (1936). *The use of multiple measurements in taxonomic problems.* Annals of Eugenics.
- [UCI Machine Learning Repository - Iris Data Set](https://archive.ics.uci.edu/dataset/53/iris)
- [Spring Framework - Aspect Oriented Programming](https://docs.spring.io/spring-framework/reference/core/aop.html)
- [Apache Commons Math](https://commons.apache.org/proper/commons-math/)
- [XChart](https://knowm.org/open-source/xchart/)

## Hazırlayan

Samet ŞAFAK
