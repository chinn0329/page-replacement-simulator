package algorithms;

import model.Frame;
import java.util.*;

public class EnhancedSecondChance implements PageReplacement {

    private int capacity;
    private List<Frame> frames;
    private int hand;

    // R and M bits
    private Map<Integer, Boolean> referenceBit;
    private Map<Integer, Boolean> modifiedBit;

    public EnhancedSecondChance(int capacity) {
        this.capacity = capacity;
        this.frames = new ArrayList<>();
        this.hand = 0;
        this.referenceBit = new HashMap<>();
        this.modifiedBit = new HashMap<>();
    }


    @Override
    public PageAccessResult accessPage(int pageNumber) {

        // HIT
        for (Frame f : frames) {
            if (f.getPageNumber() == pageNumber) {
                referenceBit.put(pageNumber, true);
                return new PageAccessResult(true, null);
            }
        }

        // FAULT
        if (frames.size() < capacity) {
            frames.add(new Frame(pageNumber));
            referenceBit.put(pageNumber, true);
            modifiedBit.put(pageNumber, false);
            return new PageAccessResult(false, null);
        }

        for (int pass = 0; pass < 2; pass++) {
            int scanned = 0;

            while (scanned < capacity) {
                Frame current = frames.get(hand);
                int page = current.getPageNumber();

                boolean R = referenceBit.getOrDefault(page, false);
                boolean M = modifiedBit.getOrDefault(page, false);

                if (!R && ((pass == 0 && !M) || (pass == 1 && M))) {
                    frames.set(hand, new Frame(pageNumber));
                    referenceBit.remove(page);
                    modifiedBit.remove(page);

                    referenceBit.put(pageNumber, true);
                    modifiedBit.put(pageNumber, false);

                    int replaced = page;
                    hand = (hand + 1) % capacity;

                    return new PageAccessResult(false, replaced);
                }

                referenceBit.put(page, false);
                hand = (hand + 1) % capacity;
                scanned++;
            }
        }

        // fallback
        int replaced = frames.get(hand).getPageNumber();
        frames.set(hand, new Frame(pageNumber));
        return new PageAccessResult(false, replaced);
    }


    @Override
    public List<Frame> getFrames() {
        return new ArrayList<>(frames);
    }
}
