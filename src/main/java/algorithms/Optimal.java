package algorithms;

import model.Frame;
import java.util.*;

public class Optimal implements PageReplacement {

    private int capacity;
    private int[] referenceString;
    private int currentIndex;
    private List<Frame> frames;

    public Optimal(int capacity, int[] referenceString) {
        this.capacity = capacity;
        this.referenceString = referenceString;
        this.currentIndex = 0;
        this.frames = new ArrayList<>();
    }

    @Override
    public PageAccessResult accessPage(int pageNumber) {

        // HIT
        for (Frame f : frames) {
            if (f.getPageNumber() == pageNumber) {
                currentIndex++;
                return new PageAccessResult(true, null);
            }
        }

        // FAULT
        Integer replaced = null;

        if (frames.size() < capacity) {
            frames.add(new Frame(pageNumber));
            currentIndex++;
            return new PageAccessResult(false, null);
        }

        int indexToReplace = -1;
        int farthest = -1;

        for (int i = 0; i < frames.size(); i++) {
            int page = frames.get(i).getPageNumber();
            int nextUse = findNextUse(page);

            if (nextUse == Integer.MAX_VALUE) {
                indexToReplace = i;
                break;
            }

            if (nextUse > farthest) {
                farthest = nextUse;
                indexToReplace = i;
            }
        }

        replaced = frames.get(indexToReplace).getPageNumber();
        frames.set(indexToReplace, new Frame(pageNumber));

        currentIndex++;
        return new PageAccessResult(false, replaced);
    }


    /**
     * Find next occurrence of a page in the future
     */
    private int findNextUse(int pageNumber) {
        for (int i = currentIndex + 1; i < referenceString.length; i++) {
            if (referenceString[i] == pageNumber) {
                return i;
            }
        }
        return Integer.MAX_VALUE; // never used again
    }

    @Override
    public List<Frame> getFrames() {
        return new ArrayList<>(frames);
    }
}
