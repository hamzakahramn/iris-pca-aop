package com.hamza.irispca.service;

import com.hamza.irispca.model.PcaResult;
import org.knowm.xchart.*;
import org.knowm.xchart.style.Styler;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.util.*;

@Service
public class VisualizationService {

    public void saveCharts(PcaResult pcaResult, String outputDir) throws IOException {
        File dir = new File(outputDir);
        if (!dir.exists() && !dir.mkdirs()) {
            throw new IOException("Çıktı klasörü oluşturulamadı: " + outputDir);
        }

        saveScatterPlot(pcaResult, outputDir);
        saveScreePlot(pcaResult, outputDir);
    }

    private void saveScatterPlot(PcaResult pcaResult, String outputDir) throws IOException {
        double[][] projected = pcaResult.getProjectedData();
        List<String> labels = pcaResult.getLabels();
        double[] ratios = pcaResult.getExplainedVarianceRatio();

        Map<String, List<Double>> xBySpecies = new LinkedHashMap<>();
        Map<String, List<Double>> yBySpecies = new LinkedHashMap<>();

        for (int i = 0; i < projected.length; i++) {
            String species = labels.get(i);
            xBySpecies.computeIfAbsent(species, k -> new ArrayList<>()).add(projected[i][0]);
            yBySpecies.computeIfAbsent(species, k -> new ArrayList<>()).add(projected[i][1]);
        }

        XYChart chart = new XYChartBuilder()
                .width(900)
                .height(650)
                .title("Iris Veri Seti - PCA 2D Dağılım Grafiği")
                .xAxisTitle(String.format("PC1 (%.2f%% Varyans)", ratios[0] * 100))
                .yAxisTitle(String.format("PC2 (%.2f%% Varyans)", ratios[1] * 100))
                .build();

        chart.getStyler().setDefaultSeriesRenderStyle(XYSeries.XYSeriesRenderStyle.Scatter);
        chart.getStyler().setChartTitleVisible(true);
        chart.getStyler().setLegendPosition(Styler.LegendPosition.InsideNE);
        chart.getStyler().setMarkerSize(8);

        for (String species : xBySpecies.keySet()) {
            chart.addSeries(species, xBySpecies.get(species), yBySpecies.get(species));
        }

        BitmapEncoder.saveBitmap(chart, outputDir + "/iris_pca_scatter", BitmapEncoder.BitmapFormat.PNG);
    }

    private void saveScreePlot(PcaResult pcaResult, String outputDir) throws IOException {
        double[] ratios = pcaResult.getExplainedVarianceRatio();
        List<String> components = new ArrayList<>();
        List<Double> percentages = new ArrayList<>();

        for (int i = 0; i < ratios.length; i++) {
            components.add("PC" + (i + 1));
            percentages.add(ratios[i] * 100.0);
        }

        CategoryChart chart = new CategoryChartBuilder()
                .width(800)
                .height(550)
                .title("PCA Açıklanan Varyans Oranları (Scree Plot)")
                .xAxisTitle("Temel Bileşenler")
                .yAxisTitle("Açıklanan Varyans (%)")
                .build();

        chart.getStyler().setLegendVisible(false);
        chart.getStyler().setLabelsVisible(true);
        chart.addSeries("Varyans (%)", components, percentages);

        BitmapEncoder.saveBitmap(chart, outputDir + "/iris_pca_scree", BitmapEncoder.BitmapFormat.PNG);
    }
}
