public enum Result implements Comparable<Result> {
    WHITE(1),
    BLACK(-1),
    DRAW(0);

    public final int value;
    Result(int value) {
        this.value = value;
    }
}