package com.hamza.irispca.model;

import java.util.List;

public class PcaResult {
    private final double[][] projectedData;
    private final double[] eigenvalues;
    private final double[] explainedVarianceRatio;
    private final double[][] eigenvectors;
    private final List<String> labels;
    private final int numComponents;

    public PcaResult(double[][] projectedData, double[] eigenvalues,
                     double[] explainedVarianceRatio, double[][] eigenvectors,
                     List<String> labels, int numComponents) {
        this.projectedData = projectedData;
        this.eigenvalues = eigenvalues;
        this.explainedVarianceRatio = explainedVarianceRatio;
        this.eigenvectors = eigenvectors;
        this.labels = labels;
        this.numComponents = numComponents;
    }

    public double[][] getProjectedData() { return projectedData; }
    public double[] getEigenvalues() { return eigenvalues; }
    public double[] getExplainedVarianceRatio() { return explainedVarianceRatio; }
    public double[][] getEigenvectors() { return eigenvectors; }
    public List<String> getLabels() { return labels; }
    public int getNumComponents() { return numComponents; }

    public void printSummary() {
        System.out.println("\n================ PCA ANALİZ SONUÇLARI ================");
        double cumulative = 0.0;
        for (int i = 0; i < eigenvalues.length; i++) {
            cumulative += explainedVarianceRatio[i] * 100.0;
            System.out.printf("PC%d -> Özdeğer: %7.4f | Açıklanan Varyans: %6.2f%% | Kümülatif: %6.2f%%%n",
                    (i + 1), eigenvalues[i], explainedVarianceRatio[i] * 100.0, cumulative);
        }
        System.out.println("------------------------------------------------------");
        System.out.println("İlk 5 Örneğin İndirgenmiş Koordinatları (PC1, PC2):");
        for (int i = 0; i < Math.min(5, projectedData.length); i++) {
            System.out.printf("Örnek %d [%-15s] -> PC1: %8.4f, PC2: %8.4f%n",
                    (i + 1), labels.get(i), projectedData[i][0], projectedData[i][1]);
        }
        System.out.println("======================================================\n");
    }
}