# Iris Veri Seti Üzerinde PCA ve Spring AOP Tabanlı İzleme Sistemi

Bu proje, makine öğrenmesinde yaygın olarak kullanılan **Iris veri seti** üzerinde **Temel Bileşenler Analizi (PCA - Principal Component Analysis)** uygulamak ve tüm analiz sürecini **Aspect Oriented Programming (AOP)** yaklaşımıyla izlemek, doğrulamak, loglamak ve performans açısından analiz etmek amacıyla Java dilinde geliştirilmiştir.

## Öğrenci Bilgileri

* **Ad Soyad:** Muhammet Hamza Kahrıman
* **Öğrenci Numarası:** 1240505054

---

## Proje Kapsamı ve Özellikler

### 1. Iris Veri Seti ve PCA İşlemleri
* **Veri Yükleme ve İnceleme:** 150 örnek ve 4 sayısal özellikten (`sepal_length`, `sepal_width`, `petal_length`, `petal_width`) oluşan Iris veri seti yüklenir; tür dağılımı (`Iris-setosa`, `Iris-versicolor`, `Iris-virginica`), ortalama, standart sapma, minimum ve maksimum değerler raporlanır.
* **Ön İşleme (Standardizasyon):** Özellikler arasındaki ölçek farklarını ortadan kaldırmak için Z-Score standardizasyonu uygulanır.
* **PCA Uygulaması:** Kovaryans matrisi oluşturulur, özdeğer (*eigenvalue*) ve özvektör (*eigenvector*) ayrıştırması yapılır, açıklanan varyans oranları hesaplanır ve 4 boyutlu veri 2 temel bileşene (`PC1`, `PC2`) indirgenir (~%95.8 toplam varyans korunumu).
* **Görselleştirme:** XChart kütüphanesi ile 2 boyutlu dağılım grafiği (`iris_pca_scatter.png`) ve açıklanan varyans grafiği (`iris_pca_scree.png`) oluşturulur.

### 2. AOP (Aspect Oriented Programming) Katmanı
İş mantığından bağımsız kesişen ilgiler (*cross-cutting concerns*) Spring AOP ile 4 ayrı Aspect sınıfında toplanmıştır:
* **`LoggingAspect` (`@Before`, `@AfterReturning`):** Tüm servis metotlarının giriş ve çıkış adımlarını SLF4J/Logback aracılığıyla hem konsola hem de `logs/iris-pca-aop.log` dosyasına kaydeder.
* **`PerformanceAspect` (`@Around`):** Her metodun çalışma süresini nanosaniye hassasiyetinde ve çalışma sırasındaki bellek değişimini ölçerek `PerformanceMetricsCollector` üzerinde toplar.
* **`ValidationAspect` (`@Before`):** Veri seti yolu, boş/NaN/negatif değerler, matris boyutları ve PCA bileşen sayısı gibi kuralları metot çalışmadan önce denetler.
* **`ExceptionHandlingAspect` (`@AfterThrowing`):** Servis katmanında veya doğrulama sırasında fırlatılan istisnaları merkezi olarak yakalar ve detaylı hata logu üretir.

---

## Kullanılan Teknolojiler

| Teknoloji | Amaç |
|---|---|
| **Java 17+** | Ana programlama dili |
| **Spring Boot & Spring AOP** | Bağımlılık yönetimi ve AspectJ tabanlı AOP altyapısı |
| **Apache Commons Math 3** | Matris çarpımı, kovaryans ve özdeğer/özvektör ayrıştırması |
| **XChart** | PCA Scatter Plot ve Scree Plot grafik üretimi |
| **SLF4J / Logback** | Konsol ve dosya tabanlı yapılandırılmış loglama |
| **Maven** | Proje ve bağımlılık yönetimi |

---

## Kurulum ve Çalıştırma

### Gereksinimler
* JDK 17 veya üzeri
* Apache Maven 3.8+

### Adımlar
1. Repoyu klonlayın:
   ```bash
   git clone [https://github.com/](https://github.com/)<hamzakahramn>/iris-pca-aop.git
   cd iris-pca-aop