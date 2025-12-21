import com.github.bhlangonijr.chesslib.move.Move;

public class Edge {
    private Solver.State to;
    private Solver.State from;

    private Score score;
    private Move move;

    public Solver.State getFrom() {
        return from;
    }


    public Solver.State getTo() {
        return to;
    }

    public Score getScore() {
        return score;
    }

    public Move getMove() {
        return move;
    }


    public Edge(Solver.State to, Solver.State from, Score score, Move move) {
        this.from = from;
        this.to = to;
        this.score = score;
        this.move = move;
    }

}
