import com.github.bhlangonijr.chesslib.Board;
import com.github.bhlangonijr.chesslib.Piece;
import com.github.bhlangonijr.chesslib.Side;
import com.github.bhlangonijr.chesslib.Square;
import com.github.bhlangonijr.chesslib.move.Move;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.*;

public class Solver {
    private final HashMap<String, Solver.State> states;
    private final Queue<Edge> queue;
    private final String seed;
    private String name;

    public Solver(Board board) {
        states = new HashMap<>();
        queue = new LinkedList<>();
        this.seed = board.getFen();
    }

    public class State {
        private final List<Pair<Solver.State, Move>> inNeighbours;
        private final List<Pair<Solver.State, Move>> outNeighbours;
        private int numUnsolvedNeighbours;
        private boolean solved;
        private final String fen;
        private Solver.State next;
        private Score score;
        private Move move;
        private boolean visited;

        private State(Board board) {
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
        }


        public Solver.State getNext() {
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

        public List<Pair<Solver.State, Move>> getNeighbours() {
            return outNeighbours;
        }

        public Move getMove() {
            return move;
        }

        @Override
        public String toString() {
            return '\n' + this.fen + '\n' + this.score.toString() + '\n';
        }
    }

    public void generate() {
        Stack<Solver.State> stack = new Stack<>();
        Board seedBoard = new Board();
        seedBoard.loadFromFen(seed);
        Solver.State seedState = getState(seedBoard);
        stack.push(seedState);
        seedState.visited = true;
        while (!stack.isEmpty()) {
            Solver.State state = stack.pop();
            Board board = new Board();
            board.loadFromFen(state.fen);
            for (Move move : board.legalMoves()) {
                Board tmpBoard = board.clone();
                tmpBoard.doMove(move);
                Solver.State otherState = getState(tmpBoard);
                if (!otherState.visited) {
                    otherState.visited = true;
                    stack.push(otherState);
                }
                state.outNeighbours.add(new Pair<>(otherState, move));
                otherState.inNeighbours.add(new Pair<>(state, move));
                state.numUnsolvedNeighbours++;
            }
        }
    }

    public Solver.State getState(Board board) {
        String fen = board.getFen(false);
        if (states.containsKey(fen)) {
            return states.get(fen);
        }
        Solver.State ret = new State(board);
        states.put(fen, ret);
        return ret;
    }

    public void solve() {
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
            Solver.State curr = action.getTo();
            curr.next = action.getFrom();
            curr.score = action.getScore();
            curr.move = action.getMove();

            for (Pair<Solver.State, Move> pair: curr.inNeighbours) {
                Solver.State state = pair.getFirst();
                if (state.solved) {
                    continue;
                }
                Move moveMade = pair.getSecond();
                Board board = new Board();
                board.loadFromFen(curr.fen);
                state.numUnsolvedNeighbours--;
                if ((curr.score.result == Result.WHITE && board.getSideToMove() == Side.BLACK)
                || (curr.score.result == Result.BLACK && board.getSideToMove() == Side.WHITE)) {
                    //exists a win
                    state.solved = true;
                } else {
                    //for all, is a loss
                    if (state.numUnsolvedNeighbours == 0) {
                        state.solved = true;
                    }
                }
                if (state.solved) {
                    queue.add(new Edge(state, curr,
                            new Score(curr.score.result, curr.score.distance + 1),
                            moveMade));
                }
            }
        } //solves all the winning positions
        for (Solver.State solver: states.values()) {
            Board board = new Board();
            board.loadFromFen(solver.fen);
            if (!solver.solved) {
                //just pick another unsolved state that doesn't result in loss
                for  (Pair<Solver.State, Move> pair: solver.outNeighbours) {
                    Solver.State otherState = pair.getFirst();
                    Move move = pair.getSecond();
                    if (!otherState.solved ||
                            (otherState.score.result != Result.WHITE && board.getSideToMove() == Side.BLACK) ||
                            (otherState.score.result != Result.BLACK && board.getSideToMove() == Side.WHITE)) {
                        solver.move = move;
                        solver.score = new Score(Result.DRAW, 0);
                    }
                }
            }
          //settle draw states
        }
    }



    public void setName(String name) {
        this.name = name;

    }

    public void export() {
        File file = new File(this.name);
        try {
            FileWriter fw = null;
            fw = new FileWriter(file);
            for (Solver.State state : states.values()) {
                Board board = new Board();
                board.loadFromFen(state.fen);
                for (Piece piece: Piece.values()) {
                    for (Square square: board.getPieceLocation(piece)) {
                        fw.append(piece.getFenSymbol()).append(square.value());
                    }

                }
                fw.append(board.getSideToMove().toString().charAt(0));
                fw.append("\n");
                fw.append(getState(board).getScore().toString());
//                for (Pair<Solver.State, Move> pair: getState(board).getNeighbours()) {
//                    fw.append(pair.getFirst().toString());
//                    fw.append(pair.getSecond().toString());
//                }
                fw.append("\n");
            }
            fw.close();
        } catch (IOException e) {
            System.out.println(e.getMessage());
        }
    }
}
