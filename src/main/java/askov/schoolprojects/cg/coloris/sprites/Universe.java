/*
 * Copyright (C) 2019  Danijel Askov
 *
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

import java.util.Random;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.scene.Group;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.transform.Scale;
import javafx.util.Duration;

/**
 * Fundo do jogo. Cada nível tem um cenário próprio (ver {@link Theme}) e, ao trocar de nível,
 * o cenário muda com um "salto no hiperespaço": rastros de luz saem do centro da tela
 * enquanto o cenário antigo se afasta e o novo chega.
 *
 * @author Danijel Askov
 */
@SuppressWarnings("unused")
public class Universe extends Sprite {

    /** Cenários na ordem dos níveis. Se o jogo tiver mais níveis que cenários, eles se repetem. */
    public enum Theme {
        STARFIELD,
        PLANETARY_SYSTEM,
        SPIRAL_GALAXY;

        public static Theme forLevel(int level) {
            Theme[] themes = values();
            return themes[Math.floorMod(level - 1, themes.length)];
        }

        private SpaceBackground create(double width, double height) {
            return switch (this) {
                case STARFIELD -> new StarfieldBackground(width, height);
                case PLANETARY_SYSTEM -> new PlanetsBackground(width, height);
                case SPIRAL_GALAXY -> new GalaxyBackground(width, height);
            };
        }
    }

    private static final Random RANDOM = new Random();
    private static final Color UNIVERSE_COLOR = Color.BLACK;
    private static final int NUM_WARP_STREAKS = 90;
    private static final Duration WARP_PEAK = Duration.seconds(0.3);
    private static final Duration OLD_SCENE_GONE = Duration.seconds(0.9);
    private static final Duration WARP_END = Duration.seconds(1.2);
    private static final Duration NEW_SCENE_SETTLED = Duration.seconds(1.8);

    private final Rectangle base = new Rectangle();
    private double width;
    private double height;

    private Theme theme = Theme.STARFIELD;
    private SpaceBackground background;
    private SpaceBackground outgoingBackground;
    private Group warpStreaks;
    private Timeline transition;

    public Universe(double width, double height) {
        base.setFill(UNIVERSE_COLOR);
        super.getChildren().add(base);
        resizeTo(width, height);
    }

    /** Redesenha o cenário atual no novo tamanho (ex.: ao entrar ou sair da tela cheia). */
    public void resizeTo(double newWidth, double newHeight) {
        if (newWidth <= 0 || newHeight <= 0) {
            return;
        }
        if (background != null && newWidth == width && newHeight == height) {
            return; // nada mudou: mantém o cenário e as animações como estão
        }

        this.width = newWidth;
        this.height = newHeight;
        base.setWidth(width);
        base.setHeight(height);

        finishTransition();
        if (background != null) {
            super.getChildren().remove(background);
            background.dispose();
        }
        background = theme.create(width, height);
        super.getChildren().add(background);
    }

    /** Mostra o cenário do nível informado; não faz nada se ele já estiver na tela. */
    public void showLevel(int level) {
        showTheme(Theme.forLevel(level));
    }

    public void showTheme(Theme newTheme) {
        if (newTheme == theme) {
            return;
        }
        theme = newTheme;
        finishTransition();

        outgoingBackground = background;
        background = newTheme.create(width, height);
        warpStreaks = createWarpStreaks();
        super.getChildren().addAll(background, warpStreaks);
        playTransition();
    }

    private void playTransition() {
        double centerX = width / 2;
        double centerY = height / 2;

        // O cenário antigo cresce e some (passamos por ele), o novo chega de perto e se assenta
        Scale outgoingZoom = new Scale(1, 1, centerX, centerY);
        Scale incomingZoom = new Scale(1.2, 1.2, centerX, centerY);
        Scale warpZoom = new Scale(0.3, 0.3, centerX, centerY);
        outgoingBackground.getTransforms().add(outgoingZoom);
        background.getTransforms().add(incomingZoom);
        warpStreaks.getTransforms().add(warpZoom);
        background.setOpacity(0);
        warpStreaks.setOpacity(0);

        transition = new Timeline(
                new KeyFrame(WARP_PEAK,
                        new KeyValue(warpStreaks.opacityProperty(), 1)),
                new KeyFrame(OLD_SCENE_GONE,
                        new KeyValue(outgoingBackground.opacityProperty(), 0, Interpolator.EASE_IN),
                        new KeyValue(outgoingZoom.xProperty(), 1.5, Interpolator.EASE_IN),
                        new KeyValue(outgoingZoom.yProperty(), 1.5, Interpolator.EASE_IN)),
                new KeyFrame(WARP_END,
                        new KeyValue(warpStreaks.opacityProperty(), 0),
                        new KeyValue(warpZoom.xProperty(), 3.5, Interpolator.EASE_IN),
                        new KeyValue(warpZoom.yProperty(), 3.5, Interpolator.EASE_IN)),
                new KeyFrame(NEW_SCENE_SETTLED,
                        new KeyValue(background.opacityProperty(), 1, Interpolator.EASE_OUT),
                        new KeyValue(incomingZoom.xProperty(), 1, Interpolator.EASE_OUT),
                        new KeyValue(incomingZoom.yProperty(), 1, Interpolator.EASE_OUT)));
        transition.setOnFinished(event -> finishTransition());
        transition.play();
    }

    /** Encerra a transição em andamento (se houver), deixando só o cenário atual, parado no lugar. */
    private void finishTransition() {
        if (transition != null) {
            transition.stop();
            transition = null;
        }
        if (outgoingBackground != null) {
            super.getChildren().remove(outgoingBackground);
            outgoingBackground.dispose();
            outgoingBackground = null;
        }
        if (warpStreaks != null) {
            super.getChildren().remove(warpStreaks);
            warpStreaks = null;
        }
        if (background != null) {
            background.setOpacity(1);
            background.getTransforms().clear();
        }
    }

    /** Rastros de luz radiais; ampliados a partir do centro, dão a sensação de velocidade da luz. */
    private Group createWarpStreaks() {
        double centerX = width / 2;
        double centerY = height / 2;
        double reach = Math.hypot(width, height) / 2;

        Group streaks = new Group();
        for (int i = 0; i < NUM_WARP_STREAKS; i++) {
            double angle = RANDOM.nextDouble() * 2 * Math.PI;
            double start = (0.04 + 0.22 * RANDOM.nextDouble()) * reach;
            double end = start + (0.03 + 0.07 * RANDOM.nextDouble()) * reach;
            double cos = Math.cos(angle);
            double sin = Math.sin(angle);

            Line streak = new Line(centerX + start * cos, centerY + start * sin, centerX + end * cos, centerY + end * sin);
            streak.setStroke(Color.web(RANDOM.nextInt(3) == 0 ? "0xFFE9A8" : "0xBFE6FF", 0.5 + 0.5 * RANDOM.nextDouble()));
            streak.setStrokeWidth(1 + 1.5 * RANDOM.nextDouble());
            streak.setStrokeLineCap(StrokeLineCap.ROUND);
            streaks.getChildren().add(streak);
        }
        streaks.setMouseTransparent(true);
        return streaks;
    }

    @Override
    public void update() {
    }

    @Override
    public double getWidth() {
        return width;
    }

    @Override
    public double getHeight() {
        return height;
    }

}
