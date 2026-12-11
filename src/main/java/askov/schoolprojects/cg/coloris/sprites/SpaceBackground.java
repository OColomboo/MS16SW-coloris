package askov.schoolprojects.cg.coloris.sprites;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.ParallelTransition;
import javafx.animation.PauseTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.SequentialTransition;
import javafx.animation.TranslateTransition;
import javafx.scene.Group;
import javafx.scene.effect.Glow;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Circle;
import javafx.scene.shape.ClosePath;
import javafx.scene.shape.CubicCurveTo;
import javafx.scene.shape.Line;
import javafx.scene.shape.MoveTo;
import javafx.scene.shape.Path;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;
import javafx.util.Duration;

/**
 * Camada de fundo do espaço (um tema por nível). Guarda as animações que cria
 * para poder pará-las quando a camada sai de cena, evitando animações órfãs rodando para sempre.
 */
abstract class SpaceBackground extends Group {

    protected static final Random RANDOM = new Random();
    /** Tamanho de referência da tela do jogo; as medidas dos fundos escalam a partir dele. */
    private static final double REFERENCE_SIZE = 650;
    private static final double CRITICAL_STAR_SIZE = 2.5;
    private static final double RELATIVE_RAY_SIZE = 5.0;

    protected final double width;
    protected final double height;
    private final List<Animation> animations = new ArrayList<>();

    protected SpaceBackground(double width, double height) {
        this.width = width;
        this.height = height;
        setMouseTransparent(true);
    }

    /** Para todas as animações e solta os nós. */
    void dispose() {
        animations.forEach(Animation::stop);
        animations.clear();
        getChildren().clear();
    }

    /** Inicia a animação e a registra para ser parada em {@link #dispose()}. */
    protected <T extends Animation> T animate(T animation) {
        animations.add(animation);
        animation.play();
        return animation;
    }

    /** Menor dimensão da tela: base para tamanhos que não devem distorcer. */
    protected double unit() {
        return Math.min(width, height);
    }

    /** Fator de escala em relação à janela padrão (1.0 em 700x650). */
    protected double scale() {
        return unit() / REFERENCE_SIZE;
    }

    protected static double between(double min, double max) {
        return min + RANDOM.nextDouble() * (max - min);
    }

    protected static Color pick(Color... colors) {
        return colors[RANDOM.nextInt(colors.length)];
    }

    /** Estrela brilhante de quatro pontas que pulsa (mesmo desenho do céu estrelado original). */
    protected Group createRayStar(double size, Color color) {
        Group star = new Group();

        if (size > CRITICAL_STAR_SIZE) {
            Path rays = new Path();
            double raySize = RELATIVE_RAY_SIZE * size;

            rays.getElements().addAll(
                    new MoveTo(raySize, 0),
                    new CubicCurveTo(0.10 * raySize, 0, 0, 0.10 * raySize, 0, raySize),
                    new CubicCurveTo(0, 0.10 * raySize, -0.10 * raySize, 0, -raySize, 0),
                    new CubicCurveTo(-0.10 * raySize, 0, 0, -0.10 * raySize, 0, -raySize),
                    new CubicCurveTo(0, -0.10 * raySize, 0.10 * raySize, 0, raySize, 0),
                    new ClosePath()
            );

            rays.setStroke(color.darker());
            rays.setFill(color.darker());
            rays.setStrokeLineJoin(StrokeLineJoin.MITER);
            rays.setStrokeMiterLimit(Double.MAX_VALUE);
            star.getChildren().add(rays);

            ScaleTransition twinkle = new ScaleTransition(Duration.seconds(1 + RANDOM.nextInt(5)), star);
            twinkle.setFromX(1);
            twinkle.setFromY(1);
            twinkle.setToX(0.1);
            twinkle.setToY(0.1);
            twinkle.setAutoReverse(true);
            twinkle.setCycleCount(Animation.INDEFINITE);
            twinkle.setDelay(Duration.seconds(RANDOM.nextInt(6)));
            animate(twinkle);
        }

        Circle body = new Circle(size);
        body.setFill(color);
        star.getChildren().add(body);
        star.setEffect(new Glow(1));
        return star;
    }

    /** Espalha pontinhos de estrela; uma parte deles cintila suavemente. */
    protected void addDustStars(int count, double maxRadius, double twinkleChance, Color... palette) {
        Group stars = new Group();
        for (int i = 0; i < count; i++) {
            double radius = between(0.25, 1.0) * maxRadius * Math.max(1, scale());
            Circle star = new Circle(RANDOM.nextDouble() * width, RANDOM.nextDouble() * height, radius, pick(palette));
            star.setOpacity(between(0.35, 1.0));
            stars.getChildren().add(star);

            if (RANDOM.nextDouble() < twinkleChance) {
                FadeTransition twinkle = new FadeTransition(Duration.seconds(between(1.5, 4.5)), star);
                twinkle.setFromValue(star.getOpacity());
                twinkle.setToValue(0.1);
                twinkle.setAutoReverse(true);
                twinkle.setCycleCount(Animation.INDEFINITE);
                twinkle.setDelay(Duration.seconds(between(0, 4)));
                animate(twinkle);
            }
        }
        getChildren().add(stars);
    }

    /** Uma estrela cadente que risca o céu de tempos em tempos, sempre em um lugar diferente. */
    protected void addShootingStar(Color color, double minPauseSeconds, double maxPauseSeconds) {
        double length = 0.14 * unit();
        double flightSeconds = 0.8;

        Line trail = new Line(0, 0, length, 0);
        trail.setStroke(new LinearGradient(0, 0, 1, 0, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.TRANSPARENT), new Stop(1, color)));
        trail.setStrokeWidth(1.6 * Math.max(1, scale()));
        trail.setStrokeLineCap(StrokeLineCap.ROUND);
        Circle head = new Circle(length, 0, 1.8 * Math.max(1, scale()), Color.WHITE);
        head.setEffect(new Glow(1));

        Group meteor = new Group(trail, head);
        meteor.setOpacity(0);
        getChildren().add(meteor);

        PauseTransition wait = new PauseTransition();
        TranslateTransition move = new TranslateTransition(Duration.seconds(flightSeconds), meteor);
        move.setInterpolator(Interpolator.EASE_IN);
        FadeTransition fadeIn = new FadeTransition(Duration.seconds(0.15), meteor);
        fadeIn.setFromValue(0);
        fadeIn.setToValue(1);
        FadeTransition fadeOut = new FadeTransition(Duration.seconds(flightSeconds - 0.35), meteor);
        fadeOut.setFromValue(1);
        fadeOut.setToValue(0);
        SequentialTransition fade = new SequentialTransition(fadeIn, new PauseTransition(Duration.seconds(0.2)), fadeOut);

        Runnable aim = () -> {
            boolean towardsRight = RANDOM.nextBoolean();
            double angle = Math.toRadians(towardsRight ? between(20, 45) : between(135, 160));
            double distance = between(0.3, 0.5) * unit();
            double startX = between(0.1, 0.9) * width;
            double startY = between(0.0, 0.45) * height;

            meteor.setRotate(Math.toDegrees(angle));
            move.setFromX(startX);
            move.setFromY(startY);
            move.setToX(startX + distance * Math.cos(angle));
            move.setToY(startY + distance * Math.sin(angle));
            wait.setDuration(Duration.seconds(between(minPauseSeconds, maxPauseSeconds)));
        };
        aim.run();

        SequentialTransition cycle = new SequentialTransition(wait, new ParallelTransition(move, fade));
        cycle.setOnFinished(event -> {
            aim.run();
            cycle.playFromStart();
        });
        animate(cycle);
    }

    /**
     * Sombra esférica que se sobrepõe a um planeta de raio {@code radius} centrado na origem:
     * clareia o lado voltado para a luz e escurece o lado oposto (terminador).
     *
     * @param lightAngle direção da luz, em radianos, no sistema de coordenadas do planeta
     */
    protected static Group createSphereShading(double radius, double lightAngle) {
        double lx = Math.cos(lightAngle);
        double ly = Math.sin(lightAngle);

        Circle shadow = new Circle(radius);
        shadow.setFill(new RadialGradient(0, 0, 0.5 + 0.30 * lx, 0.5 + 0.30 * ly, 0.75, true, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.TRANSPARENT),
                new Stop(0.45, Color.rgb(0, 0, 0, 0.15)),
                new Stop(0.80, Color.rgb(0, 0, 0, 0.80)),
                new Stop(1.0, Color.rgb(0, 0, 0, 0.93))));

        Circle highlight = new Circle(radius);
        highlight.setFill(new RadialGradient(0, 0, 0.5 + 0.36 * lx, 0.5 + 0.36 * ly, 0.32, true, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.rgb(255, 255, 255, 0.32)),
                new Stop(1.0, Color.TRANSPARENT)));

        return new Group(shadow, highlight);
    }

    /** Halo de atmosfera em volta de um planeta de raio {@code radius} centrado na origem. */
    protected static Circle createAtmosphere(double radius, Color color) {
        Circle atmosphere = new Circle(radius * 1.16);
        atmosphere.setFill(new RadialGradient(0, 0, 0.5, 0.5, 0.5, true, CycleMethod.NO_CYCLE,
                new Stop(0.0, color),
                new Stop(0.84, color),
                new Stop(1.0, Color.TRANSPARENT)));
        return atmosphere;
    }

}
