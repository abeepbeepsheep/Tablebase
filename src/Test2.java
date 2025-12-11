import com.github.bhlangonijr.chesslib.Board;

public class Test2 {
    public static void main(String[] args) {
        // Creates a new chessboard in the standard initial position
        Board board = new Board();
        Board board2 = new Board();
        board2.doMove("g1f3");
        board2.doMove("g8f6");
        board2.doMove("f3g1");
        board2.doMove("f6g8");
        System.out.println(board.getZobristKey());
        System.out.println(board2.getZobristKey());
        System.out.println(board.equals(board2));
    }
}
