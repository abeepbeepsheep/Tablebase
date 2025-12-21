import com.github.bhlangonijr.chesslib.Board;
import com.github.bhlangonijr.chesslib.Piece;
import com.github.bhlangonijr.chesslib.Square;
import com.github.bhlangonijr.chesslib.move.Move;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Arrays;

public class Test2 {
    public static void main(String[] args) {
        // Creates a new chessboard in the standard initial position
        Board board = new Board();
        board.loadFromFen("8/8/8/8/8/8/8/8 - -");
        board.setPiece(Piece.WHITE_KING, Square.A7);
        board.setPiece(Piece.BLACK_KING, Square.C7);
        board.setPiece(Piece.WHITE_QUEEN, Square.A2);

        Solver solver = new Solver(board);
        solver.generate();
        System.out.println("generated");
        solver.solve();
        System.out.println("solved");
        String fen = board.getFen(false).replace("/", ",");
        System.out.println(fen);
        String name = "test3.txt";
        //new File(name).mkdir();;
        File file = new File(name);
        try {
            if (!file.exists()) {
                file.createNewFile();
            }
            System.out.println("File created");
        } catch(IOException e) {
            System.out.println(e.getMessage());
        }
        FileWriter fw = null;
        System.out.println(Piece.WHITE_KING.getPieceType());
        System.out.println(board.getPieceLocation(Piece.WHITE_KING));
        //System.out.println(Arrays.toString(board.boardToArray()));
        try {
            fw = new FileWriter(file);
            fw.append(board.getFen(false));
            fw.append("\n");
            fw.append(solver.getState(board).getScore().toString());

            fw.close();
        } catch (IOException e) {
            System.out.println(e.getMessage());
        }
    }
}
