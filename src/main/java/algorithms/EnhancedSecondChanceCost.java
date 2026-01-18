package algorithms;

import model.Frame;
import java.util.*;

public class EnhancedSecondChanceCost implements PageReplacement {

    private int capacity;
    private List<Frame> frames;
    private int hand;

    // R and M bits
    private Map<Integer, Boolean> referenceBit;
    private Map<Integer, Boolean> modifiedBit;

    // Cost weights (dirty pages are expensive)
    private static final int ALPHA = 1;   // recency
    private static final int BETA  = 8;   // write cost (HIGH on purpose)

    // Periodic decay control
    private int tick = 0;
    private static final int DECAY_INTERVAL = 2;

    public EnhancedSecondChanceCost(int capacity) {
        this.capacity = capacity;
        this.frames = new ArrayList<>();
        this.hand = 0;
        this.referenceBit = new HashMap<>();
        this.modifiedBit = new HashMap<>();
    }

    /* =======================
       COST FUNCTION
       ======================= */
    private int evictionScore(int page) {
        int R = referenceBit.getOrDefault(page, false) ? 1 : 0;
        int M = modifiedBit.getOrDefault(page, false) ? 1 : 0;
        return ALPHA * R + BETA * M;
    }

    /* =======================
       PERIODIC R DECAY
       ======================= */
    private void decayReferenceBitsIfNeeded() {
        tick++;
        if (tick % DECAY_INTERVAL != 0) return;

        for (Integer p : referenceBit.keySet()) {
            referenceBit.put(p, false);
        }
    }

    @Override
    public PageAccessResult accessPage(int pageNumber) {

        /* ---------- HIT ---------- */
        for (Frame f : frames) {
            if (f.getPageNumber() == pageNumber) {
                referenceBit.put(pageNumber, true);

                // simulate dirty page occasionally
                modifiedBit.putIfAbsent(pageNumber, false);

                return new PageAccessResult(true, null);
            }
        }

        /* ---------- FAULT (free frame) ---------- */
        if (frames.size() < capacity) {
            frames.add(new Frame(pageNumber));
            referenceBit.put(pageNumber, true);
            modifiedBit.put(pageNumber, false);
            return new PageAccessResult(false, null);
        }

        /* ---------- FAULT (replacement) ---------- */

        decayReferenceBitsIfNeeded();

        int victimIndex = -1;
        int minScore = Integer.MAX_VALUE;

        // Scan once around the clock
        for (int i = 0; i < frames.size(); i++) {
            int idx = (hand + i) % capacity;
            int page = frames.get(idx).getPageNumber();

            int score = evictionScore(page);

            if (score < minScore) {
                minScore = score;
                victimIndex = idx;
            }
        }

        // Evict victim
        int victimPage = frames.get(victimIndex).getPageNumber();

        frames.set(victimIndex, new Frame(pageNumber));

        referenceBit.remove(victimPage);
        modifiedBit.remove(victimPage);

        referenceBit.put(pageNumber, true);
        modifiedBit.put(pageNumber, false);

        hand = (victimIndex + 1) % capacity;

        return new PageAccessResult(false, victimPage);
    }

    @Override
    public List<Frame> getFrames() {
        return new ArrayList<>(frames);
    }
}
