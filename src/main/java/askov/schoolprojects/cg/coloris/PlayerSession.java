package askov.schoolprojects.cg.coloris;

import askov.schoolprojects.cg.coloris.gamelogic.GameLogic;
import askov.schoolprojects.cg.coloris.gamelogic.GameMode;
import askov.schoolprojects.cg.coloris.sprites.Block;
import askov.schoolprojects.cg.coloris.sprites.LabeledValue;
import askov.schoolprojects.cg.coloris.sprites.SquareMatrix;
import askov.schoolprojects.cg.coloris.sprites.Well;

public class PlayerSession {

    private final Well well;
    private final Block fallingBlock;
    private final Block nextBlock;
    private final GameLogic gameLogic;
    private final LabeledValue score;
    private final LabeledValue level;
    private String playerName;

    public PlayerSession(Well well, Block fallingBlock, Block nextBlock, GameLogic gameLogic,
                         LabeledValue score, LabeledValue level, String playerName) {
        this.well = well;
        this.fallingBlock = fallingBlock;
        this.nextBlock = nextBlock;
        this.gameLogic = gameLogic;
        this.score = score;
        this.level = level;
        this.playerName = playerName;
    }

    public static PlayerSession create(double width, double height, double blockSize, String playerName) {
        return create(width, height, blockSize, playerName, GameMode.CAMPAIGN, "SCORE");
    }

    public static PlayerSession create(double width, double height, double blockSize, String playerName,
                                       GameMode gameMode, String scoreLabel) {
        double squareMatrixWidth = SquareMatrix.DEFAULT_NUM_COLUMNS * blockSize;
        double squareMatrixHeight = (SquareMatrix.DEFAULT_NUM_ROWS + Block.DEFAULT_NUM_SQUARES) * blockSize;

        Well well = new Well(squareMatrixWidth, squareMatrixHeight);
        Block nextBlock = new Block(blockSize, blockSize);
        Block fallingBlock = well.getFallingBlock();

        well.setTranslateX(-well.getWidth() / 2 + width / 3.);
        well.setTranslateY(-well.getBorderSize());

        nextBlock.setTranslateX(-blockSize / 2 + 0.50 * well.getTranslateX());
        nextBlock.setTranslateY(0.15 * height);

        LabeledValue score = new LabeledValue(squareMatrixWidth, height / 6, scoreLabel, 0);
        score.setTranslateX(-score.getWidth() / 2 + (width - (width - (width / 3. + well.getWidth() / 2)) / 2));
        score.setTranslateY(-score.getHeight() / 2 + height / 2.);

        LabeledValue level = new LabeledValue(squareMatrixWidth, height / 6, "LEVEL", 1, 2);
        level.setTranslateX(score.getTranslateX());
        level.setTranslateY(score.getTranslateY() - score.getHeight() - 15);

        GameLogic gameLogic = new GameLogic(well.getSquareMatrix(), fallingBlock, nextBlock, score, level, gameMode);
        return new PlayerSession(well, fallingBlock, nextBlock, gameLogic, score, level, playerName);
    }

    public Well getWell() {
        return well;
    }

    public Block getFallingBlock() {
        return fallingBlock;
    }

    public Block getNextBlock() {
        return nextBlock;
    }

    public GameLogic getGameLogic() {
        return gameLogic;
    }

    public LabeledValue getScore() {
        return score;
    }

    public LabeledValue getLevel() {
        return level;
    }

    public String getPlayerName() {
        return playerName;
    }

    public void setPlayerName(String playerName) {
        this.playerName = playerName;
    }
}
