import com.github.bhlangonijr.chesslib.*;
import com.github.bhlangonijr.chesslib.move.Move;

public class Test {

    public static void main(String[] args) {
        // Creates a new chessboard in the standard initial position
        Board board = new Board();
        board.loadFromFen("8/8/8/8/8/8/8/8 - -");
        board.setPiece(Piece.WHITE_KING, Square.A7);
        board.setPiece(Piece.BLACK_KING, Square.H7);
        board.setPiece(Piece.WHITE_PAWN, Square.A2);
        //board.setPiece(Piece.BLACK_QUEEN, Square.G2);
        board.setSideToMove(Side.WHITE);
        Solver.generate(board);
        //System.out.println(Solver.getStatesSize());
        //print the chessboard in a human-readable form
        Solver curr = Solver.of(board);
        Solver.solve();
        Solver solver = curr;
        while (solver != null) {
            System.out.println(solver.getBoard());
            System.out.println(solver.getBoard().getFen(false));
            System.out.println(solver.getScore());
            System.out.println(solver.getMove());
            solver = solver.getNext();
        }
    }
}
