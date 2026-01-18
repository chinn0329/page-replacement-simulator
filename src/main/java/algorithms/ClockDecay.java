package algorithms;

import model.Frame;
import java.util.*;

public class ClockDecay implements PageReplacement {

    private int capacity;
    private List<Frame> frames;
    private int hand;

    // Page → reference counter (0–7)
    private Map<Integer, Integer> refCounter;

    // Global scan counter
    private int tick = 0;

    // Decay every N scans
    private static final int DECAY_INTERVAL = 2;
    private static final int MAX_REF = 7;

    public ClockDecay(int capacity) {
        this.capacity = capacity;
        this.frames = new ArrayList<>();
        this.hand = 0;
        this.refCounter = new HashMap<>();
    }

    /* =======================
       PERIODIC DECAY
       ======================= */
    private void decayIfNeeded() {
        tick++;
        if (tick % DECAY_INTERVAL != 0) return;

        for (Map.Entry<Integer, Integer> e : refCounter.entrySet()) {
            e.setValue(Math.max(e.getValue() - 1, 0));
        }
    }

    @Override
    public PageAccessResult accessPage(int pageNumber) {

        /* ---------- HIT ---------- */
        for (Frame f : frames) {
            if (f.getPageNumber() == pageNumber) {
                refCounter.put(pageNumber, MAX_REF);
                return new PageAccessResult(true, null);
            }
        }

        /* ---------- FAULT ---------- */

        // Free frame available
        if (frames.size() < capacity) {
            frames.add(new Frame(pageNumber));
            refCounter.put(pageNumber, MAX_REF);
            return new PageAccessResult(false, null);
        }

        /* ---------- CLOCK SCAN ---------- */
        while (true) {

            Frame current = frames.get(hand);
            int page = current.getPageNumber();

            decayIfNeeded();

            int r = refCounter.getOrDefault(page, 0);

            if (r == 0) {
                // Evict
                frames.set(hand, new Frame(pageNumber));
                refCounter.remove(page);
                refCounter.put(pageNumber, MAX_REF);

                int replaced = page;
                hand = (hand + 1) % capacity;
                return new PageAccessResult(false, replaced);
            }

            // Give second chance
            hand = (hand + 1) % capacity;
        }
    }

    @Override
    public List<Frame> getFrames() {
        return new ArrayList<>(frames);
    }
}
