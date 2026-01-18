package com.example.hellofx;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.XYChart;
import javafx.collections.FXCollections;

import algorithms.*;
import simulator.PagingSimulator;
import model.SimulationStep;
import utils.MetricsCalculator;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class HelloController {

    /* =======================
       FXML FIELDS
       ======================= */

    @FXML private TextField framesField;
    @FXML private TextField referenceField;
    @FXML private ChoiceBox<String> algorithmChoice;
    @FXML private CheckBox enhancedToggle;

    @FXML private TableView<SimulationStep> tableView;

    @FXML private Label faultsLabel;
    @FXML private Label hitRatioLabel;
    @FXML private Label timeLabel;
    @FXML private Label thrashingLabel;


    @FXML private TableColumn<SimulationStep, String> pageCol;
    @FXML private TableColumn<SimulationStep, String> statusCol;
    @FXML private TableColumn<SimulationStep, String> replacedCol;
    @FXML private TableColumn<SimulationStep, String> framesCol;


    @FXML private BarChart<String, Number> comparisonChart;
    @FXML private ListView<String> rankingList;

    @FXML private RadioButton faultToggle;
    @FXML private RadioButton hitToggle;

    private XYChart.Series<String, Number> comparisonSeries;

    /* =======================
       INITIALIZE
       ======================= */

    @FXML
    public void initialize() {

        algorithmChoice.getItems().addAll(
                "FIFO",
                "LRU",
                "Clock",
                "Enhanced Second Chance",
                "Optimal"
        );
        algorithmChoice.setValue("FIFO");

        pageCol.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        String.valueOf(data.getValue().getPageNumber())
                )
        );

        statusCol.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        data.getValue().isHit() ? "HIT" : "FAULT"
                )
        );

        replacedCol.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        data.getValue().getReplacedPage() == null
                                ? "-"
                                : String.valueOf(data.getValue().getReplacedPage())
                )
        );

        framesCol.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        data.getValue().getFramesSnapshot()
                                .stream()
                                .map(f -> String.valueOf(f.getPageNumber()))
                                .reduce("", (a, b) -> a + " " + b)
                )
        );

        ToggleGroup metricGroup = new ToggleGroup();
        faultToggle.setToggleGroup(metricGroup);
        hitToggle.setToggleGroup(metricGroup);
        faultToggle.setSelected(true);
    }

    /* =======================
       RUN SIMULATION
       ======================= */

    @FXML
    private void runSimulation() {

        int frames = Integer.parseInt(framesField.getText());

        String[] parts = referenceField.getText().trim().split("\\s+");
        int[] reference = new int[parts.length];
        for (int i = 0; i < parts.length; i++) {
            reference[i] = Integer.parseInt(parts[i]);
        }

        PageReplacement algorithm;
        boolean enhanced = enhancedToggle.isSelected();

        switch (algorithmChoice.getValue()) {

            case "LRU":
                algorithm = enhanced
                        ? new LRUAging(frames)
                        : new LRU(frames);
                break;

            case "Clock":
                algorithm = enhanced
                        ? new ClockDecay(frames)
                        : new Clock(frames);
                break;

            case "Enhanced Second Chance":
                algorithm = enhanced
                        ? new EnhancedSecondChanceCost(frames)
                        : new EnhancedSecondChance(frames);
                break;

            case "Optimal":
                algorithm = new Optimal(frames, reference);
                break;

            default:
                algorithm = new FIFO(frames);
        }

        PagingSimulator simulator = new PagingSimulator(reference, algorithm);

        long time = MetricsCalculator.measureExecutionTime(simulator::runSimulation);

        tableView.setItems(
                FXCollections.observableArrayList(simulator.getSteps())
        );

        faultsLabel.setText(
                "Page Faults: " +
                        MetricsCalculator.pageFaults(simulator.getSteps())
        );

        hitRatioLabel.setText(
                "Hit Ratio: " +
                        String.format("%.2f",
                                MetricsCalculator.hitRatio(simulator.getSteps()))
        );

        timeLabel.setText("Execution Time (ns): " + time);

        detectThrashing(algorithmChoice.getValue(), simulator.getSteps());

        /* =======================
           COMPARISON
           ======================= */

        if (enhanced) {
            comparisonChart.setTitle("Enhanced Algorithms Comparison");
            runEnhancedComparison(frames, reference);
        } else {
            comparisonChart.setTitle("Baseline Algorithms Comparison");
            runBaselineComparison(frames, reference);
        }
    }

    /* =======================
       COMPARISON HELPERS
       ======================= */

    private void prepareChart() {
        comparisonChart.getData().clear();
        comparisonSeries = new XYChart.Series<>();
        comparisonSeries.setName(
                hitToggle.isSelected() ? "Hit Ratio" : "Page Faults"
        );
        comparisonChart.getData().add(comparisonSeries);
    }

    private AlgorithmResult runAndMeasure(String name,
                                          PageReplacement algorithm,
                                          int[] reference) {

        PagingSimulator sim = new PagingSimulator(reference, algorithm);
        sim.runSimulation();

        int faults = MetricsCalculator.pageFaults(sim.getSteps());
        double hitRatio = MetricsCalculator.hitRatio(sim.getSteps());

        Number metric =
                hitToggle.isSelected() ? hitRatio : faults;

        comparisonSeries.getData().add(
                new XYChart.Data<>(name, metric)
        );

        return new AlgorithmResult(name, faults);
    }

    private void runBaselineComparison(int frames, int[] reference) {

        prepareChart();
        rankingList.getItems().clear();

        List<AlgorithmResult> results = new ArrayList<>();

        results.add(runAndMeasure("FIFO", new FIFO(frames), reference));
        results.add(runAndMeasure("LRU", new LRU(frames), reference));
        results.add(runAndMeasure("Clock", new Clock(frames), reference));
        results.add(runAndMeasure("ESC",
                new EnhancedSecondChance(frames), reference));
        results.add(runAndMeasure("Optimal",
                new Optimal(frames, reference), reference));

        updateRanking(results);
    }

    private void runEnhancedComparison(int frames, int[] reference) {

        prepareChart();
        rankingList.getItems().clear();

        List<AlgorithmResult> results = new ArrayList<>();

        results.add(runAndMeasure("LRU-Aging",
                new LRUAging(frames), reference));
        results.add(runAndMeasure("Clock-Decay",
                new ClockDecay(frames), reference));
        results.add(runAndMeasure("ESC-Cost",
                new EnhancedSecondChanceCost(frames), reference));
        results.add(runAndMeasure("Optimal",
                new Optimal(frames, reference), reference));

        updateRanking(results);
    }

    /* =======================
       RANKING
       ======================= */

    private void updateRanking(List<AlgorithmResult> results) {

        results.sort(Comparator.comparingInt(r -> r.faults));

        int rank = 1;
        for (AlgorithmResult r : results) {
            rankingList.getItems().add(
                    rank + ". " + r.name + " (" + r.faults + " faults)"
            );
            rank++;
        }
    }

    private static class AlgorithmResult {
        String name;
        int faults;

        AlgorithmResult(String name, int faults) {
            this.name = name;
            this.faults = faults;
        }
    }

    /* =======================
       THRASHING
       ======================= */

    private void detectThrashing(String algorithm,
                                 List<SimulationStep> steps) {

        double faultRatio = MetricsCalculator.faultRatio(steps);

        if (faultRatio > 0.7) {
            thrashingLabel.setText(
                    "⚠ Thrashing detected in " + algorithm +
                            " (Fault Ratio = " +
                            String.format("%.2f", faultRatio) + ")"
            );
        } else {
            thrashingLabel.setText("");
        }
    }
}
