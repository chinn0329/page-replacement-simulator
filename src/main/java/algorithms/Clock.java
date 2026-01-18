package algorithms;

import model.Frame;
import java.util.*;

public class Clock implements PageReplacement {

    private int capacity;
    private List<Frame> frames;
    private int hand;

    // Reference bits mapped by page number
    private Map<Integer, Boolean> referenceBits;

    public Clock(int capacity) {
        this.capacity = capacity;
        this.frames = new ArrayList<>();
        this.hand = 0;
        this.referenceBits = new HashMap<>();
    }

    @Override
    public PageAccessResult accessPage(int pageNumber) {

        // HIT
        for (Frame f : frames) {
            if (f.getPageNumber() == pageNumber) {
                referenceBits.put(pageNumber, true);
                return new PageAccessResult(true, null);
            }
        }

        // FAULT
        if (frames.size() < capacity) {
            frames.add(new Frame(pageNumber));
            referenceBits.put(pageNumber, true);
            return new PageAccessResult(false, null);
        }

        while (true) {
            Frame current = frames.get(hand);
            int page = current.getPageNumber();

            if (!referenceBits.getOrDefault(page, false)) {
                frames.set(hand, new Frame(pageNumber));
                referenceBits.remove(page);
                referenceBits.put(pageNumber, true);

                int replaced = page;
                hand = (hand + 1) % capacity;

                return new PageAccessResult(false, replaced);
            }

            referenceBits.put(page, false);
            hand = (hand + 1) % capacity;
        }
    }


    @Override
    public List<Frame> getFrames() {
        return new ArrayList<>(frames);
    }
}
