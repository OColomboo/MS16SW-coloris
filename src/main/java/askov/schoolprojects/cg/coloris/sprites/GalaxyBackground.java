package askov.schoolprojects.cg.coloris.sprites;

import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.RotateTransition;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Ellipse;
import javafx.scene.shape.Rectangle;
import javafx.scene.transform.Rotate;
import javafx.scene.transform.Scale;
import javafx.scene.transform.Translate;
import javafx.util.Duration;

/**
 * Nível 3: uma galáxia espiral inclinada girando lentamente, nebulosas coloridas que "respiram",
 * uma galáxia anã ao longe, estrelas de várias cores e estrelas cadentes.
 * <p>
 * Assim como no nível 2, os elementos ficam ancorados nos cantos para cair nas áreas livres
 * da tela de jogo (a galáxia logo abaixo do placar, as nebulosas nas laterais).
 */
final class GalaxyBackground extends SpaceBackground {

    /** Lado máximo dos canvas; telas maiores desenham menor e ampliam, evitando texturas gigantes. */
    private static final double MAX_CANVAS_SIZE = 1600;

    private static final int NUM_ARMS = 2;
    private static final int STARS_PER_ARM = 3000;
    private static final int GLOW_PUFFS_PER_ARM = 140;
    private static final int BULGE_STARS = 1400;
    private static final int DISK_STARS = 900;
    private static final double ARM_TURNS = 1.5;
    /** Raio (relativo) onde os braços começam a se desenrolar a partir do núcleo. */
    private static final double ARM_INNER_RADIUS = 0.07;
    private static final double CANVAS_MARGIN = 1.25;
    private static final double GALAXY_TILT = 0.48;
    private static final double GALAXY_ANGLE = -18;
    private static final double GALAXY_SPIN_SECONDS = 240;

    private static final Color CORE_COLOR = Color.web("0xFFF1C9");
    private static final Color ARM_COLOR = Color.web("0xB9D2FF");
    private static final Color EDGE_COLOR = Color.web("0x8E7BFF");
    private static final Color STAR_NURSERY_COLOR = Color.web("0xFF6FC8");

    private static final Color MAGENTA = Color.web("0xFF3FA4");
    private static final Color VIOLET = Color.web("0x8A4DFF");
    private static final Color DEEP_BLUE = Color.web("0x3050FF");
    private static final Color TEAL = Color.web("0x19D3C5");

    GalaxyBackground(double width, double height) {
        super(width, height);
        double u = unit();
        double galaxyX = width - 0.26 * u;
        double galaxyY = height - 0.22 * u;

        Rectangle space = new Rectangle(width, height);
        space.setFill(new RadialGradient(0, 0, galaxyX / width, galaxyY / height, 0.9, true, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("0x1A0E36")),
                new Stop(0.55, Color.web("0x07041A")),
                new Stop(1.0, Color.BLACK)));
        getChildren().add(space);

        Node nebula = createNebula();
        getChildren().add(nebula);
        FadeTransition breathe = new FadeTransition(Duration.seconds(9), nebula);
        breathe.setFromValue(1.0);
        breathe.setToValue(0.6);
        breathe.setAutoReverse(true);
        breathe.setCycleCount(Animation.INDEFINITE);
        animate(breathe);

        addDustStars(140, 1.2, 0.35,
                Color.WHITE, Color.web("0xCFE0FF"), Color.web("0xFFE7C4"), Color.web("0xFFC4E8"));

        getChildren().addAll(
                createDwarfGalaxy(width - 0.04 * u, 0.28 * u, 0.04 * u),
                createSpiralGalaxy(galaxyX, galaxyY, 0.28 * u));

        for (int i = 0; i < 9; i++) {
            Group star = createRayStar(between(2.6, 3.4) * Math.max(1, scale()),
                    pick(Color.web("0x9ECBFF"), Color.web("0xFFD9A0"), Color.web("0xFF9AD5"), Color.WHITE));
            star.setTranslateX(RANDOM.nextDouble() * width);
            star.setTranslateY(RANDOM.nextDouble() * height);
            getChildren().add(star);
        }

        addShootingStar(Color.web("0xC9D8FF"), 3, 7);
        addShootingStar(Color.web("0xFFC4E8"), 6, 12);
    }

    /** Galáxia espiral desenhada uma vez num canvas, inclinada em perspectiva e girando devagar. */
    private Node createSpiralGalaxy(double x, double y, double radius) {
        // O canvas tem uma folga além do raio para as estrelas espalhadas na ponta dos braços não serem cortadas
        double drawScale = Math.min(1, MAX_CANVAS_SIZE / (2 * CANVAS_MARGIN * radius));
        double r = radius * drawScale;
        double c = CANVAS_MARGIN * r; // centro do canvas
        Canvas canvas = new Canvas(2 * c, 2 * c);
        GraphicsContext g = canvas.getGraphicsContext2D();
        double dot = Math.max(0.8, r / 230);

        // Halo difuso da galáxia
        paintGlow(g, c, c, r, Color.web("0xB8A8FF"), 0.20);

        // Disco: estrelas fracas espalhadas entre os braços
        for (int i = 0; i < DISK_STARS; i++) {
            double distance = Math.sqrt(RANDOM.nextDouble()) * 0.9 * r;
            double angle = RANDOM.nextDouble() * 2 * Math.PI;
            g.setGlobalAlpha(between(0.10, 0.30));
            g.setFill(armColor(distance / r));
            fillDot(g, c + distance * Math.cos(angle), c + distance * Math.sin(angle), between(0.5, 1.1) * dot);
        }

        double maxTheta = ARM_TURNS * 2 * Math.PI;
        double growth = Math.log(1 / ARM_INNER_RADIUS) / maxTheta;

        for (int arm = 0; arm < NUM_ARMS; arm++) {
            double armOffset = arm * 2 * Math.PI / NUM_ARMS;

            // Gás luminoso contínuo ao longo do braço, com uma faixa de poeira escura na borda interna
            for (int i = 0; i < GLOW_PUFFS_PER_ARM; i++) {
                double t = (i + RANDOM.nextDouble()) / GLOW_PUFFS_PER_ARM;
                double theta = t * maxTheta;
                double distance = ARM_INNER_RADIUS * r * Math.exp(growth * theta);
                double angle = theta + armOffset;
                double puff = (0.05 + 0.08 * t) * r;
                g.setGlobalAlpha(1);
                paintGlow(g, c + distance * Math.cos(angle), c + distance * Math.sin(angle),
                        puff, armColor(t), 0.16 * (1 - 0.5 * t));
                if (t > 0.15) {
                    double laneDistance = 0.90 * distance;
                    paintGlow(g, c + laneDistance * Math.cos(angle - 0.12), c + laneDistance * Math.sin(angle - 0.12),
                            0.45 * puff, Color.BLACK, 0.22);
                }
            }

            // Estrelas do braço: espiral logarítmica, do núcleo amarelado até a borda azul-violeta
            for (int i = 0; i < STARS_PER_ARM; i++) {
                double t = RANDOM.nextDouble();
                double theta = t * maxTheta;
                double distance = ARM_INNER_RADIUS * r * Math.exp(growth * theta);
                double scatter = (0.02 + 0.05 * t) * r;
                double px = c + distance * Math.cos(theta + armOffset) + RANDOM.nextGaussian() * scatter;
                double py = c + distance * Math.sin(theta + armOffset) + RANDOM.nextGaussian() * scatter;

                // Pontinhos rosados: berçários de estrelas espalhados pelos braços
                if (t > 0.3 && RANDOM.nextDouble() < 0.025) {
                    g.setFill(STAR_NURSERY_COLOR);
                    g.setGlobalAlpha(0.9);
                    fillDot(g, px, py, between(1.3, 2.2) * dot);
                } else {
                    g.setFill(armColor(t));
                    g.setGlobalAlpha(between(0.35, 0.95) * (1 - 0.35 * t));
                    fillDot(g, px, py, between(0.5, 1.5) * dot);
                }
            }
        }

        // Bojo: estrelas velhas e amareladas concentradas no centro
        for (int i = 0; i < BULGE_STARS; i++) {
            double distance = Math.abs(RANDOM.nextGaussian()) * 0.14 * r;
            double angle = RANDOM.nextDouble() * 2 * Math.PI;
            g.setGlobalAlpha(between(0.2, 0.7));
            g.setFill(CORE_COLOR);
            fillDot(g, c + distance * Math.cos(angle), c + distance * Math.sin(angle), between(0.5, 1.3) * dot);
        }
        g.setGlobalAlpha(1);

        // Núcleo brilhante
        double coreRadius = 0.28 * r;
        g.setFill(new RadialGradient(0, 0, c, c, coreRadius, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.WHITE),
                new Stop(0.15, Color.web("0xFFF4D6", 0.95)),
                new Stop(0.45, Color.web("0xFFC46B", 0.40)),
                new Stop(1.0, Color.TRANSPARENT)));
        g.fillOval(c - coreRadius, c - coreRadius, 2 * coreRadius, 2 * coreRadius);

        // Centraliza o canvas na origem e devolve ao tamanho real
        canvas.setTranslateX(-c);
        canvas.setTranslateY(-c);
        Group disk = new Group(canvas);
        disk.getTransforms().add(new Scale(1 / drawScale, 1 / drawScale));

        // Gira no sentido anti-horário, com os braços "arrastando" atrás do núcleo
        Group spinner = new Group(disk);
        RotateTransition spin = new RotateTransition(Duration.seconds(GALAXY_SPIN_SECONDS), spinner);
        spin.setByAngle(-360);
        spin.setInterpolator(Interpolator.LINEAR);
        spin.setCycleCount(Animation.INDEFINITE);
        animate(spin);

        Group galaxy = new Group(spinner);
        galaxy.getTransforms().addAll(new Translate(x, y), new Rotate(GALAXY_ANGLE), new Scale(1, GALAXY_TILT));
        return galaxy;
    }

    /** Cor das estrelas conforme a distância relativa ao centro: amarelada no núcleo, azul-violeta na borda. */
    private static Color armColor(double t) {
        double clamped = Math.min(1, Math.max(0, t));
        return clamped < 0.5
                ? CORE_COLOR.interpolate(ARM_COLOR, clamped / 0.5)
                : ARM_COLOR.interpolate(EDGE_COLOR, (clamped - 0.5) / 0.5);
    }

    /** Nuvens de gás coloridas, desenhadas uma vez num canvas do tamanho da tela. */
    private Node createNebula() {
        double drawScale = Math.min(1, MAX_CANVAS_SIZE / Math.max(width, height));
        Canvas canvas = new Canvas(width * drawScale, height * drawScale);
        GraphicsContext g = canvas.getGraphicsContext2D();
        g.scale(drawScale, drawScale); // a partir daqui, desenha em coordenadas da tela
        double u = unit();

        double mainX = 0.06 * u;
        double mainY = 0.62 * height;
        // Nebulosa principal, magenta e violeta, descendo pela lateral esquerda
        paintCloud(g, mainX, mainY, 0.14 * u, 0.30 * u, 22, 0.20 * u, MAGENTA, VIOLET, DEEP_BLUE);
        // Nuvem turquesa no alto, à esquerda
        paintCloud(g, 0.10 * u, 0.08 * u, 0.14 * u, 0.08 * u, 10, 0.16 * u, TEAL, DEEP_BLUE);
        // Véu violeta na lateral direita
        paintCloud(g, width - 0.03 * u, 0.40 * height, 0.08 * u, 0.25 * u, 10, 0.16 * u, VIOLET, MAGENTA);

        // Faixas de poeira escura recortando a nebulosa principal
        for (int i = 0; i < 5; i++) {
            paintGlow(g, mainX + RANDOM.nextGaussian() * 0.08 * u, mainY + RANDOM.nextGaussian() * 0.18 * u,
                    between(0.04, 0.08) * u, Color.BLACK, 0.40);
        }

        // Estrelas recém-nascidas: um ponto nítido com um brilho rosado em volta
        for (int i = 0; i < 26; i++) {
            double cx = mainX + RANDOM.nextGaussian() * 0.12 * u;
            double cy = mainY + RANDOM.nextGaussian() * 0.25 * u;
            double core = between(0.6, 1.3) * Math.max(1, scale());
            paintGlow(g, cx, cy, 5 * core, Color.web("0xFFD6F0"), 0.45);
            g.setFill(Color.WHITE);
            fillDot(g, cx, cy, 2 * core);
        }

        canvas.getTransforms().add(new Scale(1 / drawScale, 1 / drawScale));
        return canvas;
    }

    private static void paintCloud(GraphicsContext g, double x, double y, double spreadX, double spreadY,
                                   int numPuffs, double maxPuffRadius, Color... colors) {
        for (int i = 0; i < numPuffs; i++) {
            paintGlow(g,
                    x + RANDOM.nextGaussian() * spreadX,
                    y + RANDOM.nextGaussian() * spreadY,
                    between(0.4, 1.0) * maxPuffRadius,
                    pick(colors),
                    between(0.12, 0.26));
        }
    }

    /** Mancha circular que vai de {@code color} (com {@code opacity}) no centro até transparente na borda. */
    private static void paintGlow(GraphicsContext g, double x, double y, double radius, Color color, double opacity) {
        g.setFill(new RadialGradient(0, 0, x, y, radius, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, color.deriveColor(0, 1, 1, opacity)),
                new Stop(0.5, color.deriveColor(0, 1, 1, 0.45 * opacity)),
                new Stop(1.0, Color.TRANSPARENT)));
        g.fillOval(x - radius, y - radius, 2 * radius, 2 * radius);
    }

    private static void fillDot(GraphicsContext g, double x, double y, double size) {
        g.fillOval(x - size / 2, y - size / 2, size, size);
    }

    /** Galáxia anã elíptica bem distante: só um borrão de luz alongado. */
    private static Node createDwarfGalaxy(double x, double y, double radius) {
        Ellipse glow = new Ellipse(x, y, radius, 0.38 * radius);
        glow.setFill(new RadialGradient(0, 0, 0.5, 0.5, 0.5, true, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("0xFFF6E0", 0.9)),
                new Stop(0.25, Color.web("0xE8D2FF", 0.45)),
                new Stop(1.0, Color.TRANSPARENT)));
        glow.setRotate(70);
        return glow;
    }

}
