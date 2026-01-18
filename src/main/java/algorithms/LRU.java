package algorithms;

import model.Frame;
import java.util.*;

public class LRU implements PageReplacement {

    private int capacity;

    // accessOrder = true → LinkedHashMap maintains LRU order
    private LinkedHashMap<Integer, Frame> pageMap;

    public LRU(int capacity) {
        this.capacity = capacity;
        this.pageMap = new LinkedHashMap<>(capacity, 0.75f, true);
    }

    @Override
    public PageAccessResult accessPage(int pageNumber) {

        // HIT
        if (pageMap.containsKey(pageNumber)) {
            pageMap.get(pageNumber); // update recency
            return new PageAccessResult(true, null);
        }

        // FAULT
        Integer replaced = null;

        if (pageMap.size() == capacity) {
            Integer lruPage = pageMap.keySet().iterator().next();
            pageMap.remove(lruPage);
            replaced = lruPage;
        }

        pageMap.put(pageNumber, new Frame(pageNumber));

        return new PageAccessResult(false, replaced);
    }


    @Override
    public List<Frame> getFrames() {
        return new ArrayList<>(pageMap.values());
    }
}
