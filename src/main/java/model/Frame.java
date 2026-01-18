package model;

public class Frame {

    private int pageNumber;
    private boolean referenceBit;
    private boolean dirtyBit;

    public Frame(int pageNumber) {
        this.pageNumber = pageNumber;
        this.referenceBit = true;
        this.dirtyBit = false;
    }

    public int getPageNumber() {
        return pageNumber;
    }

    public void setPageNumber(int pageNumber) {
        this.pageNumber = pageNumber;
    }

    public boolean isReferenceBit() {
        return referenceBit;
    }

    public void setReferenceBit(boolean referenceBit) {
        this.referenceBit = referenceBit;
    }

    public boolean isDirtyBit() {
        return dirtyBit;
    }

    public void setDirtyBit(boolean dirtyBit) {
        this.dirtyBit = dirtyBit;
    }

    public void resetReferenceBit() {
        this.referenceBit = false;
    }

    public void markDirty() {
        this.dirtyBit = true;
    }

    @Override
    public String toString() {
        return "Page " + pageNumber +
                " [R=" + (referenceBit ? 1 : 0) +
                ", D=" + (dirtyBit ? 1 : 0) + "]";
    }
}
