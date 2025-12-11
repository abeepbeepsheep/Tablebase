import com.github.bhlangonijr.chesslib.Board;
import com.github.bhlangonijr.chesslib.Side;
import com.github.bhlangonijr.chesslib.move.Move;

import java.util.*;

public class Solver {
    private static final HashMap<String, Solver> states = new HashMap<>();
    private static final Queue<Edge> queue = new LinkedList<>();
    private final List<Pair<Solver, Move>> inNeighbours;
    private final List<Pair<Solver, Move>> outNeighbours;
    private int numUnsolvedNeighbours;
    private boolean solved;
    private final String fen;
    private Solver next;
    private Score score;
    private Move move;
    private boolean visited;

    private Solver(Board board) {
        this.fen = board.getFen(false);
        this.numUnsolvedNeighbours = 0;
        this.solved = false;
        this.visited = false;
        this.inNeighbours = new ArrayList<>();
        this.outNeighbours = new ArrayList<>();
        if (board.isMated() && board.getSideToMove() == Side.WHITE) {
            this.score = new Score(Result.BLACK, 0);
            this.next = null;
            this.solved = true;
            queue.add(new Edge(this, null, score, null));
        } else if (board.isMated() && board.getSideToMove() == Side.BLACK) {
            this.score = new Score(Result.WHITE, 0);
            this.next = null;
            this.solved = true;
            queue.add(new Edge(this, null, score, null));
        } else if (board.isDraw()) {
            this.score = new Score(Result.DRAW, 0);
            this.next = null;
            this.solved = true;
            queue.add(new Edge(this, null, score, null));
        }

//            Solver tmpSolver = null;
//            if (board.getSideToMove() == Side.WHITE) {
//                Score tmp = neighbours.getFirst().score;
//                for (Solver solver : neighbours) {
//                    if (new Score.WhiteCompare().compare(tmp, solver.score) >= 0) {
//                        tmp = new Score(solver.score.result, solver.score.distance);
//                        tmpSolver = solver;
//                    }
//                }
//                score = tmp;
//                score.distance += 1;
//                next = tmpSolver;
//            } else {
//                Score tmp = neighbours.getFirst().score;
//                for (Solver solver : neighbours) {
//                    if (new Score.BlackCompare().compare(tmp, solver.score) >= 0) {
//                        tmp = new Score(solver.score.result, solver.score.distance);
//                        tmpSolver = solver;
//                    }
//                }
//                score = tmp;
//                score.distance += 1;
//                next = tmpSolver;
//            }
    }
    public static void generate(Board seed) {
        Stack<Solver> stack = new Stack<>();
        stack.push(Solver.of(seed));
        Solver.of(seed).visited = true;
        while (!stack.isEmpty()) {
            Solver solver = stack.pop();
            Board board = new Board();
            board.loadFromFen(solver.fen);
            for (Move move : board.legalMoves()) {
                Board tmpBoard = board.clone();
                tmpBoard.doMove(move);
                Solver otherSolver = Solver.of(tmpBoard);
                if (!otherSolver.visited) {
                    otherSolver.visited = true;
                    stack.push(otherSolver);
                }
                solver.outNeighbours.add(new Pair<>(otherSolver, move));
                otherSolver.inNeighbours.add(new Pair<>(solver, move));
                solver.numUnsolvedNeighbours++;
            }
        }
    }
    public static void solve() {
        //TODO
        //while there is something in queue:
            //use the result
            //if the result is same colour (e.g. WHITE) as something adjacent, can push (WHITE) node into queue
            //exists a winning move
            //otherwise, if result is not same colour (WHITE win on BLACK move), check for number of unsolved neighbours
            //if all neighbours are solved, push node into queue, because have no other choice
            //for all moves, are losing

        while (!queue.isEmpty()) {
            Edge action = queue.poll();
            Solver curr = action.getTo();
            curr.next = action.getFrom();
            curr.score = action.getScore();
            curr.move = action.getMove();

            for (Pair<Solver, Move> pair: curr.inNeighbours) {
                Solver solver = pair.getFirst();
                if (solver.solved) {
                    continue;
                }
                Move moveMade = pair.getSecond();
                Board board = new Board();
                board.loadFromFen(curr.fen);
                solver.numUnsolvedNeighbours--;
                if ((curr.score.result == Result.WHITE && board.getSideToMove() == Side.BLACK)
                || (curr.score.result == Result.BLACK && board.getSideToMove() == Side.WHITE)) {
                    //exists a win
                    solver.solved = true;
                } else {
                    //for all, is a loss
                    if (solver.numUnsolvedNeighbours == 0) {
                        solver.solved = true;
                    }
                }
                if (solver.solved) {
                    queue.add(new Edge(solver, curr,
                            new Score(curr.score.result, curr.score.distance + 1),
                            moveMade));
                }
            }
        } //solves all the winning positions
        for (Solver solver: states.values()) {
          //TODO settle draw states
        }
    }
//TODO generate the states with explicit stack, not recursion stack; prevent stackoverflow error
    public static Solver of(Board board) {
        String fen = board.getFen(false);
        if (states.containsKey(fen)) {
            return states.get(fen);
        }
        Solver solver = new Solver(board);
        states.put(fen, solver);
        return solver;
    }

    public Solver getNext() {
        return next;
    }

    public Score getScore() {
        return score;
    }

    public Board getBoard() {
        Board board = new Board();
        board.loadFromFen(fen);
        return board;
    }

    public List<Pair<Solver, Move>> getNeighbours() {
        return outNeighbours;
    }

    public Move getMove() {
        return move;
    }

    @Override
    public String toString() {
        Board board = new Board();
        board.loadFromFen(fen);
        return '\n' + board.toString() + '\n' + score.toString() + '\n';
    }

    public static int getStatesSize() {
        return states.size();

    }
}
