package algorithms;

import java.util.List;
import model.Frame;

public interface PageReplacement {

    PageAccessResult accessPage(int pageNumber);

    List<Frame> getFrames();
}
