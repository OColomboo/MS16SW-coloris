package askov.schoolprojects.cg.coloris.sprites;

import javafx.geometry.Bounds;
import javafx.geometry.VPos;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.Text;

@SuppressWarnings("unused")
public class NameEntryPanel extends Frame {

    public static final int NUM_LETTERS = 3;

    private static final Color BACKGROUND_COLOR = Color.web("0x111100");
    private static final int NUM_VERTICAL_SEGMENTS = 18;
    private static final Color SELECTED_FILL = Color.web("0xEEEE00");
    private static final Color LETTER_FILL = Color.WHITE;
    private static final Font TITLE_FONT = new GameFont(GameFont.FontType.MAIN_GAME_FONT, 24).getFont();
    private static final Font LETTER_FONT = new GameFont(GameFont.FontType.MAIN_GAME_FONT, 54).getFont();
    private static final Font HINT_FONT = new GameFont(GameFont.FontType.MAIN_GAME_FONT, 16).getFont();
    private static final double LETTER_COLUMN_WIDTH = 42;
    private static final double UNDERLINE_HEIGHT = 4;

    private final char[] letters = new char[NUM_LETTERS];
    private final Text[] letterTexts = new Text[NUM_LETTERS];
    private final Rectangle underline = new Rectangle(LETTER_COLUMN_WIDTH - 10, UNDERLINE_HEIGHT, SELECTED_FILL);
    private final double lettersLeft;
    private final double underlineY;
    private int selectedIndex;

    public NameEntryPanel(double width, double height) {
        super(width, height, NUM_VERTICAL_SEGMENTS, BACKGROUND_COLOR);

        double centerX = super.borderSize + width / 2;

        Text title = createCenteredText("ENTER NAME", TITLE_FONT, centerX, super.borderSize + 0.17 * height, width);
        title.setFill(LabeledValue.LABEL_FILL_GRADIENT);

        Text hint = createCenteredText("ENTER - OK", HINT_FONT, centerX, super.borderSize + 0.87 * height, width);
        hint.setFill(Color.GRAY);

        lettersLeft = centerX - NUM_LETTERS * LETTER_COLUMN_WIDTH / 2;
        double lettersCenterY = super.borderSize + 0.5 * height;
        for (int i = 0; i < NUM_LETTERS; i++) {
            letters[i] = 'A';
            letterTexts[i] = new Text();
            letterTexts[i].setFont(LETTER_FONT);
            letterTexts[i].setTextOrigin(VPos.CENTER);
            letterTexts[i].setTranslateY(lettersCenterY);
        }
        underlineY = lettersCenterY + LETTER_FONT.getSize() / 2 - 2;

        super.getChildren().addAll(title, hint, underline);
        super.getChildren().addAll(letterTexts);
        refresh();
    }

    private static Text createCenteredText(String content, Font font, double centerX, double centerY, double maxWidth) {
        Text text = new Text(content);
        text.setFont(font);
        text.setTextOrigin(VPos.CENTER);
        Bounds bounds = text.getLayoutBounds();
        double scale = Math.min(1, 0.9 * maxWidth / bounds.getWidth());
        text.setScaleX(scale);
        text.setScaleY(scale);
        text.setTranslateX(centerX - bounds.getMinX() - bounds.getWidth() / 2);
        text.setTranslateY(centerY);
        return text;
    }

    public void nextLetter() {
        letters[selectedIndex] = letters[selectedIndex] == 'Z' ? 'A' : (char) (letters[selectedIndex] + 1);
        refresh();
    }

    public void previousLetter() {
        letters[selectedIndex] = letters[selectedIndex] == 'A' ? 'Z' : (char) (letters[selectedIndex] - 1);
        refresh();
    }

    public void moveRight() {
        selectedIndex = Math.min(selectedIndex + 1, NUM_LETTERS - 1);
        refresh();
    }

    public void moveLeft() {
        selectedIndex = Math.max(selectedIndex - 1, 0);
        refresh();
    }

    public void typeLetter(char letter) {
        char upper = Character.toUpperCase(letter);
        if (upper < 'A' || upper > 'Z') {
            return;
        }
        letters[selectedIndex] = upper;
        moveRight();
    }

    public String getName() {
        return new String(letters);
    }

    private void refresh() {
        for (int i = 0; i < NUM_LETTERS; i++) {
            Text text = letterTexts[i];
            text.setText(String.valueOf(letters[i]));
            text.setFill(i == selectedIndex ? SELECTED_FILL : LETTER_FILL);
            Bounds bounds = text.getLayoutBounds();
            text.setTranslateX(lettersLeft + (i + 0.5) * LETTER_COLUMN_WIDTH - bounds.getMinX() - bounds.getWidth() / 2);
        }
        underline.setTranslateX(lettersLeft + selectedIndex * LETTER_COLUMN_WIDTH + (LETTER_COLUMN_WIDTH - underline.getWidth()) / 2);
        underline.setTranslateY(underlineY);
    }

}
