public enum Result implements Comparable<Result> {
    WHITE(1),
    BLACK(-1),
    DRAW(0);

    public final int value;
    private Result(int value) {
        this.value = value;
    }
}