package algorithms;

import model.Frame;
import java.util.*;

public class LRUAging implements PageReplacement {

    private int capacity;

    // Page → Frame
    private Map<Integer, Frame> frames;

    // Page → aging counter (0–255)
    private Map<Integer, Integer> ageMap;

    // Global time
    private int tick = 0;

    // Decay every N accesses
    private static final int DECAY_INTERVAL = 2;

    public LRUAging(int capacity) {
        this.capacity = capacity;
        this.frames = new HashMap<>();
        this.ageMap = new HashMap<>();
    }

    /* =======================
       AGE DECAY (PERIODIC)
       ======================= */
    private void decayAgesIfNeeded() {
        tick++;
        if (tick % DECAY_INTERVAL != 0) return;

        for (Map.Entry<Integer, Integer> entry : ageMap.entrySet()) {
            entry.setValue(entry.getValue() >> 1);
        }
    }

    @Override
    public PageAccessResult accessPage(int pageNumber) {

        // Periodic decay (NOT every access)
        decayAgesIfNeeded();

        /* ---------- HIT ---------- */
        if (frames.containsKey(pageNumber)) {
            // Boost MSB on access
            ageMap.put(pageNumber, ageMap.get(pageNumber) | 128);
            return new PageAccessResult(true, null);
        }

        /* ---------- FAULT ---------- */
        Integer replaced = null;

        // Free frame
        if (frames.size() < capacity) {
            frames.put(pageNumber, new Frame(pageNumber));
            ageMap.put(pageNumber, 128);
            return new PageAccessResult(false, null);
        }

        // Find page with MIN age
        int victimPage = -1;
        int minAge = Integer.MAX_VALUE;

        for (Map.Entry<Integer, Integer> entry : ageMap.entrySet()) {
            if (entry.getValue() < minAge) {
                minAge = entry.getValue();
                victimPage = entry.getKey();
            }
        }

        // Evict victim
        frames.remove(victimPage);
        ageMap.remove(victimPage);
        replaced = victimPage;

        // Insert new page
        frames.put(pageNumber, new Frame(pageNumber));
        ageMap.put(pageNumber, 128);

        return new PageAccessResult(false, replaced);
    }

    @Override
    public List<Frame> getFrames() {
        return new ArrayList<>(frames.values());
    }
}
