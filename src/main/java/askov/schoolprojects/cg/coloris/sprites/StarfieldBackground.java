package askov.schoolprojects.cg.coloris.sprites;

import javafx.scene.Group;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

/** Nível 1: o céu estrelado original do Coloris (fundo preto com estrelas azuis que pulsam). */
final class StarfieldBackground extends SpaceBackground {

    private static final Color SKY_COLOR = Color.BLACK;
    private static final Color STAR_COLOR = Color.web("0x68C5F4");
    private static final int NUM_STARS = 50;
    private static final double MAX_STAR_SIZE = 3.0;

    StarfieldBackground(double width, double height) {
        super(width, height);

        getChildren().add(new Rectangle(width, height, SKY_COLOR));

        for (int i = 0; i < NUM_STARS; i++) {
            Group star = createRayStar(RANDOM.nextDouble() * MAX_STAR_SIZE, STAR_COLOR);
            star.setTranslateX(RANDOM.nextDouble() * width);
            star.setTranslateY(RANDOM.nextDouble() * height);
            getChildren().add(star);
        }
    }

}
