package model;

import java.util.List;

public class SimulationStep {

    private int pageNumber;
    private boolean hit;
    private Integer replacedPage;   // NEW (null if no replacement)
    private List<Frame> framesSnapshot;

    // Existing constructor (no replacement)
    public SimulationStep(int pageNumber,
                          boolean hit,
                          List<Frame> framesSnapshot) {
        this.pageNumber = pageNumber;
        this.hit = hit;
        this.framesSnapshot = framesSnapshot;
        this.replacedPage = null;
    }

    // NEW constructor (with replacement)
    public SimulationStep(int pageNumber,
                          boolean hit,
                          Integer replacedPage,
                          List<Frame> framesSnapshot) {
        this.pageNumber = pageNumber;
        this.hit = hit;
        this.replacedPage = replacedPage;
        this.framesSnapshot = framesSnapshot;
    }

    public int getPageNumber() {
        return pageNumber;
    }

    public boolean isHit() {
        return hit;
    }

    public Integer getReplacedPage() {
        return replacedPage;
    }

    public List<Frame> getFramesSnapshot() {
        return framesSnapshot;
    }
}
