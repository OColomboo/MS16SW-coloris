package askov.schoolprojects.cg.coloris.gamelogic;

import askov.schoolprojects.cg.coloris.sprites.Square;
import java.util.List;
import java.util.Random;

public class PieceSequence {

    private final Random random;

    public PieceSequence(long seed) {
        random = new Random(seed);
    }

    public Square.SquareColor[] nextTrio() {
        List<Square.SquareColor> colors = Square.getActiveSquareColors();
        Square.SquareColor[] trio = new Square.SquareColor[3];
        for (int i = 0; i < trio.length; i++) {
            trio[i] = colors.get(random.nextInt(colors.size()));
        }
        return trio;
    }
}
