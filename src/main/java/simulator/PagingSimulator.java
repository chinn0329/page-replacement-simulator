package simulator;

import algorithms.PageReplacement;
import algorithms.PageAccessResult;
import model.SimulationStep;
import model.Frame;

import java.util.ArrayList;
import java.util.List;

public class PagingSimulator {

    private int[] referenceString;
    private PageReplacement algorithm;
    private List<SimulationStep> steps;

    public PagingSimulator(int[] referenceString,
                           PageReplacement algorithm) {
        this.referenceString = referenceString;
        this.algorithm = algorithm;
        this.steps = new ArrayList<>();
    }

    /**
     * Runs the paging simulation step-by-step
     */
    public void runSimulation() {

        steps.clear();

        for (int page : referenceString) {

            // Ask algorithm what happened
            PageAccessResult result = algorithm.accessPage(page);

            // Snapshot of frames AFTER access
            List<Frame> snapshot = algorithm.getFrames();

            // Record the step
            SimulationStep step = new SimulationStep(
                    page,
                    result.isHit(),                 // TRUE hit only if page already existed
                    result.getReplacedPage(),       // null if no replacement
                    snapshot
            );

            steps.add(step);
        }
    }

    /**
     * Returns all recorded simulation steps
     */
    public List<SimulationStep> getSteps() {
        return steps;
    }
}
