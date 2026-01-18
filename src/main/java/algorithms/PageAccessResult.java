package algorithms;

public class PageAccessResult {

    private final boolean hit;
    private final Integer replacedPage;

    public PageAccessResult(boolean hit, Integer replacedPage) {
        this.hit = hit;
        this.replacedPage = replacedPage;
    }

    public boolean isHit() {
        return hit;
    }

    public Integer getReplacedPage() {
        return replacedPage;
    }
}
