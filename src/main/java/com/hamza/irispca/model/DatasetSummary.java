package com.hamza.irispca.model;

import java.util.Map;

public class DatasetSummary {
    private final int totalSamples;
    private final int featureCount;
    private final String[] featureNames;
    private final Map<String, Long> speciesDistribution;
    private final double[] means;
    private final double[] stdDevs;
    private final double[] mins;
    private final double[] maxs;

    public DatasetSummary(int totalSamples, int featureCount, String[] featureNames,
                          Map<String, Long> speciesDistribution,
                          double[] means, double[] stdDevs, double[] mins, double[] maxs) {
        this.totalSamples = totalSamples;
        this.featureCount = featureCount;
        this.featureNames = featureNames;
        this.speciesDistribution = speciesDistribution;
        this.means = means;
        this.stdDevs = stdDevs;
        this.mins = mins;
        this.maxs = maxs;
    }

    public void printSummary() {
        System.out.println("\n================ IRIS VERİ SETİ ÖZETİ ================");
        System.out.printf("Toplam Örnek Sayısı : %d%n", totalSamples);
        System.out.printf("Özellik Sayısı      : %d%n", featureCount);
        System.out.println("Tür Dağılımı        : " + speciesDistribution);
        System.out.println("------------------------------------------------------");
        System.out.printf("%-18s | %-8s | %-8s | %-8s | %-8s%n",
                "Özellik", "Ortalama", "Std Sapma", "Min", "Max");
        System.out.println("------------------------------------------------------");
        for (int i = 0; i < featureCount; i++) {
            System.out.printf("%-18s | %-8.3f | %-8.3f | %-8.3f | %-8.3f%n",
                    featureNames[i], means[i], stdDevs[i], mins[i], maxs[i]);
        }
        System.out.println("======================================================\n");
    }
}