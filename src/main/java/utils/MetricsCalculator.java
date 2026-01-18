package utils;

import model.SimulationStep;
import java.util.List;

public class MetricsCalculator {

    public static int totalReferences(List<SimulationStep> steps) {
        return steps.size();
    }

    public static int pageFaults(List<SimulationStep> steps) {
        int faults = 0;
        for (SimulationStep step : steps) {
            if (!step.isHit()) {
                faults++;
            }
        }
        return faults;
    }

    public static int pageHits(List<SimulationStep> steps) {
        return totalReferences(steps) - pageFaults(steps);
    }

    public static double hitRatio(List<SimulationStep> steps) {
        if (steps.isEmpty()) return 0.0;
        return (double) pageHits(steps) / totalReferences(steps);
    }

    public static double faultRatio(List<SimulationStep> steps) {
        if (steps.isEmpty()) return 0.0;
        return (double) pageFaults(steps) / totalReferences(steps);
    }

    public static long measureExecutionTime(Runnable simulationTask) {
        long start = System.nanoTime();
        simulationTask.run();
        long end = System.nanoTime();
        return end - start;
    }
}
