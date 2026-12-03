/* Ad=Muhammet Hamza Kahrıman
   No:1240505054
   HOCAM ÖDEVİ TEK YAPTIĞIM İÇİN AD-SOYAD VE NUMARAMI BURAYA GİRDİM. */

package com.hamza.irispca;

import com.hamza.irispca.metrics.PerformanceMetricsCollector;
import com.hamza.irispca.model.DatasetSummary;
import com.hamza.irispca.model.IrisRecord;
import com.hamza.irispca.model.PcaResult;
import com.hamza.irispca.service.IrisDatasetService;
import com.hamza.irispca.service.PcaAnalysisService;
import com.hamza.irispca.service.VisualizationService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.util.List;

@SpringBootApplication
public class IrisPcaAopApplication {

    public static void main(String[] args) {
        SpringApplication.run(IrisPcaAopApplication.class, args);
    }

    @Bean
    public CommandLineRunner runPipeline(IrisDatasetService datasetService,
                                         PcaAnalysisService pcaService,
                                         VisualizationService visualizationService,
                                         PerformanceMetricsCollector metricsCollector) {
        return args -> {
            System.out.println("======================================================");
            System.out.println("  IRIS VERİ SETİ PCA ANALİZİ VE AOP İZLEME SİSTEMİ");
            System.out.println("  Hazırlayan: Muhammet Hamza Kahrıman (1240505054)");
            System.out.println("======================================================\n");

            // 1. Veri setini yükle
            List<IrisRecord> records = datasetService.loadDataset("iris.csv");

            // 2. Veri seti içeriğini ve istatistiklerini analiz et
            DatasetSummary summary = datasetService.inspectDataset(records);
            summary.printSummary();

            // 3. Ön işleme (Z-score standardizasyon)
            double[][] standardizedMatrix = datasetService.standardizeFeatures(records);
            List<String> labels = records.stream().map(IrisRecord::getSpecies).toList();

            // 4. PCA uygula (4 boyuttan 2 boyuta indirgeme)
            PcaResult pcaResult = pcaService.applyPca(standardizedMatrix, labels, 2);
            pcaResult.printSummary();

            // 5. Sonuçları görselleştir (output/ klasörüne PNG kaydeder)
            visualizationService.saveCharts(pcaResult, "output");
            System.out.println("Grafikler kaydedildi: output/iris_pca_scatter.png ve output/iris_pca_scree.png");

            // 6. AOP Veri Doğrulama ve Hata Yönetimi Testi (Kontrollü Hata)
            System.out.println("\n--- AOP Hata Yönetimi ve Doğrulama Testi Başlıyor ---");
            try {
                // 4 özellikli veri setinde 10 bileşen isteyerek ValidationAspect'i tetikliyoruz
                pcaService.applyPca(standardizedMatrix, labels, 10);
            } catch (IllegalArgumentException ex) {
                System.out.println("Beklenen doğrulama hatası yakalandı: " + ex.getMessage());
            }

            // 7. Toplanan tüm AOP performans metriklerini raporla
            metricsCollector.printReport();
        };
    }
}
