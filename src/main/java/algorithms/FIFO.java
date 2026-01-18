package algorithms;

import model.Frame;
import java.util.*;

public class FIFO implements PageReplacement {

    private int capacity;
    private Queue<Frame> queue;

    public FIFO(int capacity) {
        this.capacity = capacity;
        this.queue = new LinkedList<>();
    }

    @Override
    public PageAccessResult accessPage(int pageNumber) {

        // HIT
        for (Frame f : queue) {
            if (f.getPageNumber() == pageNumber) {
                return new PageAccessResult(true, null);
            }
        }

        // FAULT
        Integer replaced = null;

        if (queue.size() == capacity) {
            Frame victim = queue.poll();
            replaced = victim.getPageNumber();
        }

        queue.add(new Frame(pageNumber));

        return new PageAccessResult(false, replaced);
    }

    @Override
    public List<Frame> getFrames() {
        return new ArrayList<>(queue);
    }
}

