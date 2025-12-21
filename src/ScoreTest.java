public class ScoreTest {
    public static void main(String[] args) {
        Score slowWhite = new Score(Result.WHITE, 100);
        Score fastWhite = new Score(Result.WHITE, 1);
        Score slowBlack = new Score(Result.BLACK, 100);
        Score fastBlack = new Score(Result.BLACK, 1);
        Score slowDraw = new Score(Result.DRAW, 100);
        Score fastDraw = new Score(Result.DRAW, 1);

        //testing preference for colour
        System.out.println(new Score.WhiteCompare().compare(slowWhite, slowBlack)); //neg
        System.out.println(new Score.WhiteCompare().compare(fastBlack, slowWhite)); //pos
        System.out.println(new Score.WhiteCompare().compare(fastDraw, slowWhite)); //pos
        System.out.println(new Score.WhiteCompare().compare(slowDraw, fastBlack)); //neg

        System.out.println();
        System.out.println(new Score.BlackCompare().compare(slowWhite, slowBlack)); //pos
        System.out.println(new Score.BlackCompare().compare(fastDraw, slowBlack)); //pos
        System.out.println(new Score.BlackCompare().compare(slowBlack, fastWhite)); //neg
        System.out.println(new Score.BlackCompare().compare(slowDraw, fastWhite)); //neg


        //testing preference for speed
        System.out.println();
        System.out.println(new Score.WhiteCompare().compare(slowWhite, fastWhite)); //pos
        System.out.println(new Score.WhiteCompare().compare(slowDraw, fastDraw)); //pos
        System.out.println(new Score.WhiteCompare().compare(slowBlack, fastBlack)); //neg

        System.out.println();
        System.out.println(new Score.BlackCompare().compare(slowWhite, fastWhite)); //neg
        System.out.println(new Score.BlackCompare().compare(slowDraw, fastDraw)); //pos
        System.out.println(new Score.BlackCompare().compare(slowBlack, fastBlack)); //pos
    }
}
