import com.github.bhlangonijr.chesslib.move.Move;

public class Edge {
    private Solver to;
    private Solver from;

    private Score score;
    private Move move;

    public Solver getFrom() {
        return from;
    }

    public void setFrom(Solver from) {
        this.from = from;
    }

    public Solver getTo() {
        return to;
    }

    public void setTo(Solver to) {
        this.to = to;
    }

    public Score getScore() {
        return score;
    }

    public void setScore(Score score) {
        this.score = score;
    }

    public Move getMove() {
        return move;
    }

    public void setMove(Move move) {
        this.move = move;
    }

    public Edge(Solver to, Solver from, Score score, Move move) {
        this.from = from;
        this.to = to;
        this.score = score;
        this.move = move;
    }

}
