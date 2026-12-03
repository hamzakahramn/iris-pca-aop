package com.hamza.irispca.aspect;

import com.hamza.irispca.model.IrisRecord;
import com.hamza.irispca.model.PcaResult;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.List;

@Aspect
@Component
@Order(4)
public class ValidationAspect {

    private static final Logger logger = LoggerFactory.getLogger(ValidationAspect.class);

    @Before("execution(* com.hamza.irispca.service.IrisDatasetService.loadDataset(..)) && args(resourcePath)")
    public void validateResourcePath(String resourcePath) {
        logger.info("[DOĞRULAMA] Veri seti yolu kontrol ediliyor: {}", resourcePath);
        if (resourcePath == null || resourcePath.isBlank()) {
            throw new IllegalArgumentException("Veri seti dosya yolu boş olamaz.");
        }
    }

    @Before("execution(* com.hamza.irispca.service.IrisDatasetService.standardizeFeatures(..)) && args(records)")
    public void validateRecords(List<IrisRecord> records) {
        logger.info("[DOĞRULAMA] Iris kayıtları kontrol ediliyor...");
        if (records == null || records.isEmpty()) {
            throw new IllegalArgumentException("Veri seti boş veya null olamaz.");
        }
        for (int i = 0; i < records.size(); i++) {
            double[] features = records.get(i).toFeatureArray();
            for (double val : features) {
                if (Double.isNaN(val) || Double.isInfinite(val) || val <= 0) {
                    throw new IllegalArgumentException(
                            "Geçersiz sayısal değer tespit edildi (Satır: " + (i + 1) + ", Değer: " + val + ")");
                }
            }
            if (records.get(i).getSpecies() == null || records.get(i).getSpecies().isBlank()) {
                throw new IllegalArgumentException("Eksik tür etiketi (Satır: " + (i + 1) + ")");
            }
        }
        logger.info("[DOĞRULAMA] {} kayıt başarıyla doğrulandı.", records.size());
    }

    @Before("execution(* com.hamza.irispca.service.PcaAnalysisService.applyPca(..)) && args(standardizedMatrix, labels, numComponents)")
    public void validatePcaInputs(double[][] standardizedMatrix, List<String> labels, int numComponents) {
        logger.info("[DOĞRULAMA] PCA matris ve bileşen parametreleri kontrol ediliyor...");
        if (standardizedMatrix == null || standardizedMatrix.length == 0 || standardizedMatrix[0].length == 0) {
            throw new IllegalArgumentException("PCA için verilen matris boş olamaz.");
        }
        int rows = standardizedMatrix.length;
        int cols = standardizedMatrix[0].length;

        if (labels == null || labels.size() != rows) {
            throw new IllegalArgumentException("Etiket sayısı ile örnek sayısı eşleşmiyor.");
        }
        if (numComponents < 1 || numComponents > cols) {
            throw new IllegalArgumentException(
                    "Bileşen sayısı 1 ile " + cols + " arasında olmalıdır. Girilen değer: " + numComponents);
        }
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                if (Double.isNaN(standardizedMatrix[i][j]) || Double.isInfinite(standardizedMatrix[i][j])) {
                    throw new IllegalArgumentException("Matriste NaN veya Infinite değer bulunuyor.");
                }
            }
        }
        logger.info("[DOĞRULAMA] PCA giriş verisi geçerli ({}x{}, hedef bileşen: {}).", rows, cols, numComponents);
    }

    @Before("execution(* com.hamza.irispca.service.VisualizationService.saveCharts(..)) && args(pcaResult, outputDir)")
    public void validateVisualizationInputs(PcaResult pcaResult, String outputDir) {
        logger.info("[DOĞRULAMA] Görselleştirme parametreleri kontrol ediliyor...");
        if (pcaResult == null || pcaResult.getProjectedData() == null) {
            throw new IllegalArgumentException("Görselleştirilecek PCA sonucu null olamaz.");
        }
        if (pcaResult.getNumComponents() < 2) {
            throw new IllegalArgumentException("2D grafik için en az 2 temel bileşen gereklidir.");
        }
        if (outputDir == null || outputDir.isBlank()) {
            throw new IllegalArgumentException("Çıktı klasör yolu boş olamaz.");
        }
    }
}
