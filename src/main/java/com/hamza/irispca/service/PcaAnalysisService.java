package com.hamza.irispca.service;

import com.hamza.irispca.model.PcaResult;
import org.apache.commons.math3.linear.Array2DRowRealMatrix;
import org.apache.commons.math3.linear.EigenDecomposition;
import org.apache.commons.math3.linear.RealMatrix;
import org.apache.commons.math3.stat.correlation.Covariance;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

@Service
public class PcaAnalysisService {

    public PcaResult applyPca(double[][] standardizedMatrix, List<String> labels, int numComponents) {
        RealMatrix dataMatrix = new Array2DRowRealMatrix(standardizedMatrix);

        // 1. Kovaryans matrisini hesapla
        RealMatrix covarianceMatrix = new Covariance(dataMatrix).getCovarianceMatrix();

        // 2. Özdeğer (Eigenvalue) ve Özvektör (Eigenvector) ayrıştırması yap
        EigenDecomposition eigen = new EigenDecomposition(covarianceMatrix);
        double[] rawEigenvalues = eigen.getRealEigenvalues();
        int featureCount = rawEigenvalues.length;

        // 3. Özdeğerleri büyükten küçüğe sırala
        Integer[] indices = new Integer[featureCount];
        for (int i = 0; i < featureCount; i++) {
            indices[i] = i;
        }
        Arrays.sort(indices, Comparator.comparingDouble((Integer idx) -> rawEigenvalues[idx]).reversed());

        double[] sortedEigenvalues = new double[featureCount];
        double[][] sortedEigenvectors = new double[featureCount][featureCount];
        double totalVariance = 0.0;

        for (int i = 0; i < featureCount; i++) {
            int originalIdx = indices[i];
            sortedEigenvalues[i] = rawEigenvalues[originalIdx];
            totalVariance += sortedEigenvalues[i];
            sortedEigenvectors[i] = eigen.getEigenvector(originalIdx).toArray();
        }

        // 4. Açıklanan varyans oranlarını hesapla
        double[] explainedVarianceRatio = new double[featureCount];
        for (int i = 0; i < featureCount; i++) {
            explainedVarianceRatio[i] = sortedEigenvalues[i] / totalVariance;
        }

        // 5. İlk 'numComponents' özvektör ile projeksiyon matrisi (W) oluştur
        double[][] projectionWeights = new double[featureCount][numComponents];
        for (int row = 0; row < featureCount; row++) {
            for (int col = 0; col < numComponents; col++) {
                projectionWeights[row][col] = sortedEigenvectors[col][row];
            }
        }
        RealMatrix weightMatrix = new Array2DRowRealMatrix(projectionWeights);

        // 6. Veriyi yeni uzaya yansıt (Y = Z * W)
        RealMatrix projectedMatrix = dataMatrix.multiply(weightMatrix);

        return new PcaResult(
                projectedMatrix.getData(),
                sortedEigenvalues,
                explainedVarianceRatio,
                sortedEigenvectors,
                labels,
                numComponents
        );
    }
}
