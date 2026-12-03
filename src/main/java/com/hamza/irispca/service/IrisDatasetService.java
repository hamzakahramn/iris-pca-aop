package com.hamza.irispca.service;

import com.hamza.irispca.model.DatasetSummary;
import com.hamza.irispca.model.IrisRecord;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class IrisDatasetService {

    private static final String[] FEATURE_NAMES = {
            "Sepal Length (cm)", "Sepal Width (cm)", "Petal Length (cm)", "Petal Width (cm)"
    };

    public List<IrisRecord> loadDataset(String resourcePath) throws IOException {
        List<IrisRecord> records = new ArrayList<>();
        ClassPathResource resource = new ClassPathResource(resourcePath);

        if (!resource.exists()) {
            throw new IOException("Veri seti bulunamadı: src/main/resources/" + resourcePath);
        }

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;

                // Başlık satırı varsa atla (harf ile başlıyorsa)
                if (Character.isLetter(line.charAt(0))) continue;

                String[] parts = line.split(",");
                // Kaggle formatında ilk sütun Id ise (6 sütun), onu atla
                int offset = (parts.length == 6) ? 1 : 0;
                if (parts.length < 5) continue;

                double sepalLength = Double.parseDouble(parts[offset].trim());
                double sepalWidth = Double.parseDouble(parts[offset + 1].trim());
                double petalLength = Double.parseDouble(parts[offset + 2].trim());
                double petalWidth = Double.parseDouble(parts[offset + 3].trim());
                String species = parts[offset + 4].trim();

                records.add(new IrisRecord(sepalLength, sepalWidth, petalLength, petalWidth, species));
            }
        }
        return records;
    }

    public DatasetSummary inspectDataset(List<IrisRecord> records) {
        int n = records.size();
        int cols = 4;
        double[] means = new double[cols];
        double[] stdDevs = new double[cols];
        double[] mins = {Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE};
        double[] maxs = {Double.MIN_VALUE, Double.MIN_VALUE, Double.MIN_VALUE, Double.MIN_VALUE};

        for (IrisRecord r : records) {
            double[] f = r.toFeatureArray();
            for (int j = 0; j < cols; j++) {
                means[j] += f[j];
                mins[j] = Math.min(mins[j], f[j]);
                maxs[j] = Math.max(maxs[j], f[j]);
            }
        }
        for (int j = 0; j < cols; j++) {
            means[j] /= n;
        }

        for (IrisRecord r : records) {
            double[] f = r.toFeatureArray();
            for (int j = 0; j < cols; j++) {
                stdDevs[j] += Math.pow(f[j] - means[j], 2);
            }
        }
        for (int j = 0; j < cols; j++) {
            stdDevs[j] = Math.sqrt(stdDevs[j] / (n - 1));
        }

        Map<String, Long> distribution = records.stream()
                .collect(Collectors.groupingBy(IrisRecord::getSpecies, TreeMap::new, Collectors.counting()));

        return new DatasetSummary(n, cols, FEATURE_NAMES, distribution, means, stdDevs, mins, maxs);
    }

    public double[][] standardizeFeatures(List<IrisRecord> records) {
        int n = records.size();
        int cols = 4;
        double[][] raw = new double[n][cols];
        double[] means = new double[cols];
        double[] stdDevs = new double[cols];

        for (int i = 0; i < n; i++) {
            raw[i] = records.get(i).toFeatureArray();
            for (int j = 0; j < cols; j++) {
                means[j] += raw[i][j];
            }
        }
        for (int j = 0; j < cols; j++) {
            means[j] /= n;
        }

        for (int i = 0; i < n; i++) {
            for (int j = 0; j < cols; j++) {
                stdDevs[j] += Math.pow(raw[i][j] - means[j], 2);
            }
        }
        for (int j = 0; j < cols; j++) {
            stdDevs[j] = Math.sqrt(stdDevs[j] / (n - 1));
        }

        double[][] standardized = new double[n][cols];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < cols; j++) {
                standardized[i][j] = (raw[i][j] - means[j]) / stdDevs[j];
            }
        }
        return standardized;
    }
}