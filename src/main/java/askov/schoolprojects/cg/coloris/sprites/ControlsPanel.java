/*
 * This file is part of Coloris.
 *
 * Coloris is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * Coloris is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package askov.schoolprojects.cg.coloris.sprites;

import javafx.geometry.Bounds;
import javafx.geometry.VPos;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import java.util.ArrayList;
import java.util.List;

/**
 * Menu panel listing the game controls, with a single BACK option below them.
 */
@SuppressWarnings("unused")
public class ControlsPanel extends GameMenu {

    private static final Font DESCRIPTION_FONT = new GameFont(GameFont.FontType.MAIN_GAME_FONT, 16).getFont();
    private static final Font SECTION_FONT = new GameFont(GameFont.FontType.MAIN_GAME_FONT, 16).getFont();
    private static final Color SECTION_FILL = Color.web("0xEEEE00");
    private static final double KEY_CAP_SIZE = 20;
    private static final double KEY_CAP_GAP = 3;
    private static final double COLUMN_GAP = 12;
    private static final int NUM_CONTENT_ROWS = 21;

    private record Shortcut(String description, KeyCap... keyCaps) {

        double keysWidth() {
            double keysWidth = (keyCaps.length - 1) * KEY_CAP_GAP;
            for (KeyCap keyCap : keyCaps) {
                keysWidth += keyCap.getWidth();
            }
            return keysWidth;
        }

    }

    public ControlsPanel(double width, double height, Runnable backAction) {
        super(width, height, NUM_CONTENT_ROWS, new MenuOption("BACK", backAction));

        Shortcut[] gameShortcuts = {
            new Shortcut("MOVE", arrow(KeyCap.Arrow.LEFT), arrow(KeyCap.Arrow.RIGHT)),
            new Shortcut("SHIFT COLORS", arrow(KeyCap.Arrow.UP)),
            new Shortcut("SPEED UP", arrow(KeyCap.Arrow.DOWN)),
            new Shortcut("SWITCH BLOCK", key("C")),
            new Shortcut("PAUSE", key("P")),
            new Shortcut("QUIT TO MENU", key("ESC"))
        };
        Shortcut[] menuShortcuts = {
            new Shortcut("NAVIGATE", arrow(KeyCap.Arrow.UP), arrow(KeyCap.Arrow.DOWN)),
            new Shortcut("SELECT", key("ENTER")),
            new Shortcut("BACK", key("ESC")),
            new Shortcut("FULL SCREEN", key("F"))
        };

        List<Node> rows = new ArrayList<>();
        rows.add(createSectionTitle("GAME"));
        for (Shortcut shortcut : gameShortcuts) {
            rows.add(createRow(shortcut, calculateKeysWidth(gameShortcuts)));
        }

        rows.add(createSectionTitle("2 PLAYERS"));
        rows.add(createVersusHeader(width));
        rows.add(createVersusRow("MOVE", key("A"), key("D"), arrow(KeyCap.Arrow.LEFT), arrow(KeyCap.Arrow.RIGHT)));
        rows.add(createVersusRow("SHIFT COLORS", key("W"), null, arrow(KeyCap.Arrow.UP), null));
        rows.add(createVersusRow("SPEED UP", key("S"), null, arrow(KeyCap.Arrow.DOWN), null));
        rows.add(createVersusRow("SWITCH BLOCK", key("Q"), null, key("SHIFT"), null));

        rows.add(createSectionTitle("MENU"));
        for (Shortcut shortcut : menuShortcuts) {
            rows.add(createRow(shortcut, calculateKeysWidth(menuShortcuts)));
        }

        double keysColumnWidth = calculateKeysWidth(gameShortcuts);
        double rowsWidth = 0;
        for (Node row : rows) {
            if (!(row instanceof Text)) {
                rowsWidth = Math.max(rowsWidth, row.getLayoutBounds().getWidth());
            }
        }

        for (int i = 0; i < rows.size(); i++) {
            Node row = rows.get(i);
            if (row instanceof Text) {
                Bounds bounds = row.getLayoutBounds();
                row.setTranslateX(super.borderSize + width / 2 - bounds.getMinX() - bounds.getWidth() / 2);
            } else {
                row.setTranslateX(super.borderSize + (width - rowsWidth) / 2);
            }
            row.setTranslateY(getRowCenterY(i));
            super.getChildren().add(row);
        }
    }

    private static KeyCap arrow(KeyCap.Arrow arrow) {
        return new KeyCap(KEY_CAP_SIZE, arrow);
    }

    private static KeyCap key(String label) {
        return new KeyCap(KEY_CAP_SIZE, label);
    }

    private static Text createSectionTitle(String title) {
        Text titleText = new Text(title);
        titleText.setFont(SECTION_FONT);
        titleText.setFill(SECTION_FILL);
        titleText.setTextOrigin(VPos.CENTER);
        return titleText;
    }

    private static Group createRow(Shortcut shortcut, double keysColumnWidth) {
        Group row = new Group();

        double keyX = (keysColumnWidth - shortcut.keysWidth()) / 2;
        for (KeyCap keyCap : shortcut.keyCaps()) {
            keyCap.setTranslateX(keyX);
            keyCap.setTranslateY(-KEY_CAP_SIZE / 2);
            row.getChildren().add(keyCap);
            keyX += keyCap.getWidth() + KEY_CAP_GAP;
        }

        Text descriptionText = new Text(shortcut.description());
        descriptionText.setFont(DESCRIPTION_FONT);
        descriptionText.setFill(LabeledValue.LABEL_FILL_GRADIENT);
        descriptionText.setTextOrigin(VPos.CENTER);
        descriptionText.setTranslateX(keysColumnWidth + COLUMN_GAP);
        row.getChildren().add(descriptionText);

        return row;
    }

    private static double calculateKeysWidth(Shortcut[] shortcuts) {
        double keysWidth = 0;
        for (Shortcut shortcut : shortcuts) {
            keysWidth = Math.max(keysWidth, shortcut.keysWidth());
        }
        return keysWidth;
    }

    private static Group createVersusHeader(double width) {
        Group header = new Group();
        Text p1Title = new Text("PLAYER 1");
        p1Title.setFont(SECTION_FONT);
        p1Title.setFill(Color.web("0x00AADD"));
        p1Title.setTextOrigin(VPos.CENTER);

        Text p2Title = new Text("PLAYER 2");
        p2Title.setFont(SECTION_FONT);
        p2Title.setFill(Color.web("0xFF7700"));
        p2Title.setTextOrigin(VPos.CENTER);

        double p1X = width * 0.50;
        double p2X = width * 0.78;
        p1Title.setTranslateX(p1X - p1Title.getLayoutBounds().getWidth() / 2);
        p2Title.setTranslateX(p2X - p2Title.getLayoutBounds().getWidth() / 2);
        header.getChildren().addAll(p1Title, p2Title);
        return header;
    }

    private static Group createVersusRow(String action, KeyCap p1A, KeyCap p1B,
                                         KeyCap p2A, KeyCap p2B) {
        Group row = new Group();

        Text actionText = new Text(action);
        actionText.setFont(DESCRIPTION_FONT);
        actionText.setFill(LabeledValue.LABEL_FILL_GRADIENT);
        actionText.setTextOrigin(VPos.CENTER);
        actionText.setTranslateX(0);
        row.getChildren().add(actionText);

        addTableKeys(row, 130, p1A, p1B);
        addTableKeys(row, 205, p2A, p2B);
        return row;
    }

    private static void addTableKeys(Group row, double startX, KeyCap first, KeyCap second) {
        double keyX = startX;
        if (first != null) {
            first.setTranslateX(keyX);
            first.setTranslateY(-KEY_CAP_SIZE / 2);
            row.getChildren().add(first);
            keyX += first.getWidth() + KEY_CAP_GAP;
        }
        if (second != null) {
            second.setTranslateX(keyX);
            second.setTranslateY(-KEY_CAP_SIZE / 2);
            row.getChildren().add(second);
        }
    }

}
