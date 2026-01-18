package simulator;


import algorithms.*;
import model.SimulationStep;
import utils.MetricsCalculator;

import java.util.List;

public class BackendTest {

    public static void main(String[] args) {

        // ===== INPUT CONFIGURATION =====
        int frames = 3;
        int[] referenceString = {7, 0, 1, 2, 0, 3, 0, 4};

        System.out.println("============================================");
        System.out.println(" VIRTUAL MEMORY PAGE REPLACEMENT COMPARISON ");
        System.out.println("============================================");
        System.out.println("Frames           : " + frames);
        System.out.print("Reference String : ");
        for (int p : referenceString) {
            System.out.print(p + " ");
        }
        System.out.println("\n");

        // ===== RUN COMPARISON =====
        runAlgorithm("FIFO", new FIFO(frames), referenceString);
        runAlgorithm("LRU", new LRU(frames), referenceString);
        runAlgorithm("Optimal", new Optimal(frames, referenceString), referenceString);
        runAlgorithm("Clock", new Clock(frames), referenceString);
        runAlgorithm("Enhanced Second Chance",
                new EnhancedSecondChance(frames), referenceString);
    }

    private static void runAlgorithm(String name,
                                     PageReplacement algorithm,
                                     int[] referenceString) {

        PagingSimulator simulator =
                new PagingSimulator(referenceString, algorithm);

        long executionTime = MetricsCalculator.measureExecutionTime(
                simulator::runSimulation
        );

        List<SimulationStep> steps = simulator.getSteps();

        int faults = MetricsCalculator.pageFaults(steps);
        int hits = MetricsCalculator.pageHits(steps);
        double hitRatio = MetricsCalculator.hitRatio(steps);
        double faultRatio = MetricsCalculator.faultRatio(steps);

        System.out.println("Algorithm : " + name);
        System.out.println("--------------------------------------------");
        System.out.println("Total References : " + steps.size());
        System.out.println("Page Faults      : " + faults);
        System.out.println("Page Hits        : " + hits);
        System.out.printf ("Hit Ratio         : %.2f%n", hitRatio);
        System.out.printf ("Fault Ratio       : %.2f%n", faultRatio);
        System.out.println("Execution Time    : " + executionTime + " ns");
        System.out.println();
    }
}
