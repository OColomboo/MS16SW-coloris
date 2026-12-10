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

    private static final Font DESCRIPTION_FONT = new GameFont(GameFont.FontType.MAIN_GAME_FONT, 18).getFont();
    private static final Font SECTION_FONT = new GameFont(GameFont.FontType.MAIN_GAME_FONT, 18).getFont();
    private static final Color SECTION_FILL = Color.web("0xEEEE00");
    private static final double KEY_CAP_SIZE = 20;
    private static final double KEY_CAP_GAP = 3;
    private static final double COLUMN_GAP = 12;
    private static final int NUM_CONTENT_ROWS = 12;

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

        double keysColumnWidth = 0;
        for (Shortcut shortcut : gameShortcuts) {
            keysColumnWidth = Math.max(keysColumnWidth, shortcut.keysWidth());
        }
        for (Shortcut shortcut : menuShortcuts) {
            keysColumnWidth = Math.max(keysColumnWidth, shortcut.keysWidth());
        }

        List<Node> rows = new ArrayList<>();
        rows.add(createSectionTitle("GAME"));
        for (Shortcut shortcut : gameShortcuts) {
            rows.add(createRow(shortcut, keysColumnWidth));
        }
        rows.add(createSectionTitle("MENU"));
        for (Shortcut shortcut : menuShortcuts) {
            rows.add(createRow(shortcut, keysColumnWidth));
        }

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

}
