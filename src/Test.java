import com.github.bhlangonijr.chesslib.*;

public class Test {

    public static void main(String[] args) {
        // Creates a new chessboard in the standard initial position
        Board board = new Board();
        board.loadFromFen("8/8/8/8/8/8/8/8 - -");
        board.setPiece(Piece.WHITE_KING, Square.A7);
        board.setPiece(Piece.BLACK_KING, Square.C7);
        board.setPiece(Piece.WHITE_ROOK, Square.G2);
        //board.setPiece(Piece.BLACK_QUEEN, Square.G2);
        board.setSideToMove(Side.WHITE);
        Solver solver = new Solver(board);
        solver.generate();
        System.out.println("generated");
        solver.setName("KRr.txt");
        solver.solve();
        System.out.println("solved");
        //System.out.println(Solver.getStatesSize());
        //print the chessboard in a human-readable form
        Solver.State curr = solver.getState(board);
        System.out.println(curr.getScore());
        Solver.State state = curr;
        while (state != null) {
            System.out.println(state.getBoard().getFen(false));
            System.out.println(state.getMove());
            state = state.getNext();
        }
        solver.export();
        System.out.println("exported");
    }
}
