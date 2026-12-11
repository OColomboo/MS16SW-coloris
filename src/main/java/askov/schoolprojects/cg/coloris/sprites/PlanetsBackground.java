package askov.schoolprojects.cg.coloris.sprites;

import javafx.animation.Animation;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.RotateTransition;
import javafx.animation.Timeline;
import javafx.animation.TranslateTransition;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.scene.Group;
import javafx.scene.effect.GaussianBlur;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Ellipse;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;
import javafx.scene.transform.Rotate;
import javafx.scene.transform.Scale;
import javafx.util.Duration;

/**
 * Nível 2: um sistema planetário. Um gigante gasoso com anéis e uma lua em órbita,
 * um gigante de gelo, um planeta rochoso com crateras, asteroides à deriva e estrelas cadentes,
 * todos iluminados por um sol que fica fora da tela, no canto superior direito.
 * <p>
 * Os planetas ficam ancorados nos cantos (e não em frações da largura) para cair nas áreas
 * livres da tela de jogo: abaixo do placar, na faixa da direita e atrás do logo. Em tela cheia
 * eles acabam nas margens laterais, longe do poço.
 */
final class PlanetsBackground extends SpaceBackground {

    /** Achatamento dos anéis e da órbita da lua (efeito de perspectiva). */
    private static final double RING_TILT = 0.30;
    /** Inclinação do eixo do gigante gasoso, em graus. */
    private static final double GIANT_AXIS_TILT = -20;
    private static final double MOON_ORBIT_SECONDS = 32;

    /** Um anel do gigante gasoso; raio e espessura são relativos ao raio do planeta. */
    private record Ring(double radius, double thickness, Color color) {}

    private static final Ring[] RINGS = {
            new Ring(1.36, 0.05, Color.web("0xA88C68", 0.35)),
            new Ring(1.49, 0.12, Color.web("0xE0C9A0", 0.55)),
            new Ring(1.64, 0.10, Color.web("0xF2E4C8", 0.70)),
            new Ring(1.77, 0.05, Color.web("0xBFA17A", 0.45)),
            // divisão escura entre 1.80 e 1.90
            new Ring(1.98, 0.14, Color.web("0xE9D7B4", 0.55)),
            new Ring(2.13, 0.04, Color.web("0xCDB48C", 0.30)),
    };

    private static final Color[] GAS_GIANT_BANDS = {
            Color.web("0xE8C79A"), Color.web("0xD19A66"), Color.web("0xF0DCB8"), Color.web("0xB5734A"),
            Color.web("0xE3B98A"), Color.web("0xC98B5A"), Color.web("0x9C6440"),
    };

    private final double sunX;
    private final double sunY;

    PlanetsBackground(double width, double height) {
        super(width, height);
        double u = unit();
        sunX = width + 0.05 * u;
        sunY = -0.06 * u;

        Rectangle sky = new Rectangle(width, height);
        sky.setFill(new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("0x05040F")), new Stop(1, Color.web("0x130A2C"))));

        Circle sunGlow = new Circle(sunX, sunY, 0.65 * u);
        sunGlow.setFill(new RadialGradient(0, 0, 0.5, 0.5, 0.5, true, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("0xFFF0C0", 0.55)),
                new Stop(0.20, Color.web("0xFFB050", 0.25)),
                new Stop(0.55, Color.web("0xFF6A30", 0.06)),
                new Stop(1.0, Color.TRANSPARENT)));

        getChildren().addAll(sky, sunGlow);
        addDustStars(110, 1.3, 0.3, Color.WHITE, Color.web("0xFFF4D6"), Color.web("0xCFE3FF"));
        addAsteroids(7);

        getChildren().addAll(
                createDistantPlanet(width - 0.04 * u, 0.62 * u, 0.02 * u),
                createIceGiant(0.04 * u, height - 0.05 * u, 0.22 * u),
                createRockyPlanet(0.08 * u, 0.07 * u, 0.045 * u),
                createRingedGiant(width - 0.21 * u, height - 0.235 * u, 0.09 * u));

        addShootingStar(Color.web("0xFFF1C8"), 5, 11);
    }

    /** Direção (em radianos) de um ponto da tela até o sol. */
    private double lightAngleAt(double x, double y) {
        return Math.atan2(sunY - y, sunX - x);
    }

    private Group createRingedGiant(double x, double y, double radius) {
        double localLight = lightAngleAt(x, y) - Math.toRadians(GIANT_AXIS_TILT);

        Group bands = new Group();
        int colorIndex = RANDOM.nextInt(GAS_GIANT_BANDS.length);
        for (double bandY = -radius; bandY < radius; ) {
            double bandHeight = between(0.07, 0.20) * radius;
            Rectangle band = new Rectangle(-radius, bandY, 2 * radius, bandHeight + 1);
            band.setFill(GAS_GIANT_BANDS[colorIndex++ % GAS_GIANT_BANDS.length]);
            bands.getChildren().add(band);
            bandY += bandHeight;
        }
        // A "grande tempestade" do planeta
        Ellipse storm = new Ellipse(0.32 * radius, 0.30 * radius, 0.22 * radius, 0.10 * radius);
        storm.setFill(Color.web("0xC0573A"));
        storm.setStroke(Color.web("0xF0A878", 0.7));
        storm.setStrokeWidth(0.03 * radius);
        bands.getChildren().add(storm);

        Group body = new Group(clippedSurface(bands, radius, 0.035 * radius), createSphereShading(radius, localLight));

        Group backRings = createRings(radius, false);
        Group frontRings = createRings(radius, true);
        Circle atmosphere = createAtmosphere(radius, Color.web("0xFFC98A", 0.30));

        Group moon = createMoon(0.15 * radius, localLight);

        // A ordem de desenho (viewOrder: menor = mais à frente) põe os anéis
        // de trás atrás do planeta e os da frente na frente.
        atmosphere.setViewOrder(3);
        backRings.setViewOrder(2);
        body.setViewOrder(0);
        frontRings.setViewOrder(-2);

        Group system = new Group(atmosphere, backRings, body, frontRings, moon);
        system.getTransforms().add(new Rotate(GIANT_AXIS_TILT));
        system.setTranslateX(x);
        system.setTranslateY(y);

        animateMoonOrbit(moon, 2.6 * radius);
        return system;
    }

    /** Metade dos anéis: a de trás fica atrás do planeta e a da frente, na frente. */
    private static Group createRings(double radius, boolean frontHalf) {
        Group rings = new Group();
        for (Ring ring : RINGS) {
            Circle circle = new Circle(ring.radius() * radius);
            circle.setFill(null);
            circle.setStroke(ring.color());
            circle.setStrokeWidth(ring.thickness() * radius);
            rings.getChildren().add(circle);
        }
        double extent = 3 * radius;
        rings.setClip(frontHalf
                ? new Rectangle(-extent, 0, 2 * extent, extent)
                : new Rectangle(-extent, -extent, 2 * extent, extent));
        // Achata os círculos em elipses: os anéis ficam mais finos nas pontas, como em perspectiva
        rings.getTransforms().add(new Scale(1, RING_TILT));
        return rings;
    }

    private Group createMoon(double radius, double lightAngle) {
        Circle surface = new Circle(radius);
        surface.setFill(Color.web("0xBDB8B0"));

        Group craters = new Group();
        for (int i = 0; i < 5; i++) {
            Circle crater = randomPointInDisk(0.7 * radius, between(0.10, 0.22) * radius);
            crater.setFill(Color.web("0x8A857D"));
            craters.getChildren().add(crater);
        }
        return new Group(surface, craters, createSphereShading(radius, lightAngle));
    }

    /** A lua gira em volta do gigante e some atrás dele na metade de trás da órbita. */
    private void animateMoonOrbit(Group moon, double orbitRadius) {
        double orbitRadiusY = orbitRadius * RING_TILT;
        DoubleProperty phase = new SimpleDoubleProperty();
        phase.addListener((observable, oldValue, newValue) -> {
            double angle = newValue.doubleValue();
            double depth = Math.sin(angle); // > 0: na frente do planeta; < 0: atrás
            moon.setTranslateX(orbitRadius * Math.cos(angle));
            moon.setTranslateY(orbitRadiusY * depth);
            moon.setScaleX(0.85 + 0.15 * depth);
            moon.setScaleY(0.85 + 0.15 * depth);
            moon.setViewOrder(depth >= 0 ? -3 : 4);
        });

        double start = RANDOM.nextDouble() * 2 * Math.PI;
        Timeline orbit = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(phase, start)),
                new KeyFrame(Duration.seconds(MOON_ORBIT_SECONDS), new KeyValue(phase, start + 2 * Math.PI, Interpolator.LINEAR)));
        orbit.setCycleCount(Animation.INDEFINITE);
        phase.set(start);
        animate(orbit);
    }

    private Group createIceGiant(double x, double y, double radius) {
        double light = lightAngleAt(x, y);

        Circle surface = new Circle(radius);
        surface.setFill(new RadialGradient(0, 0, 0.5 + 0.2 * Math.cos(light), 0.5 + 0.2 * Math.sin(light), 0.7, true, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("0x3FA6B0")),
                new Stop(0.6, Color.web("0x17606C")),
                new Stop(1.0, Color.web("0x0A2F3A"))));

        // Faixas de nuvens levemente onduladas
        Group clouds = new Group();
        for (int i = 0; i < 14; i++) {
            Ellipse cloud = new Ellipse(between(-0.3, 0.3) * radius, between(-0.95, 0.95) * radius,
                    between(0.7, 1.3) * radius, between(0.025, 0.07) * radius);
            cloud.setFill(Color.web(RANDOM.nextBoolean() ? "0x8FE3E6" : "0x0D4652", between(0.18, 0.35)));
            cloud.setRotate(between(-7, 7));
            clouds.getChildren().add(cloud);
        }
        // Um vórtice branco de tempestade
        for (int i = 0; i < 3; i++) {
            Ellipse ring = new Ellipse(0.38 * radius, -0.42 * radius, (0.13 - 0.04 * i) * radius, (0.06 - 0.018 * i) * radius);
            ring.setFill(null);
            ring.setStroke(Color.web("0xE6FBFF", 0.35 + 0.15 * i));
            ring.setStrokeWidth(0.012 * radius);
            clouds.getChildren().add(ring);
        }

        Group planet = new Group(
                createAtmosphere(radius, Color.web("0x6FE0E8", 0.22)),
                surface,
                clippedSurface(clouds, radius, 0.02 * radius),
                createSphereShading(radius, light));
        planet.setTranslateX(x);
        planet.setTranslateY(y);
        return planet;
    }

    private Group createRockyPlanet(double x, double y, double radius) {
        double light = lightAngleAt(x, y);

        Circle surface = new Circle(radius);
        surface.setFill(new RadialGradient(0, 0, 0.5 + 0.2 * Math.cos(light), 0.5 + 0.2 * Math.sin(light), 0.7, true, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("0xD2704A")),
                new Stop(0.6, Color.web("0x9A4026")),
                new Stop(1.0, Color.web("0x5A2414"))));

        Group details = new Group();
        // Manchas escuras de poeira
        for (int i = 0; i < 7; i++) {
            Ellipse patch = new Ellipse(between(-0.7, 0.7) * radius, between(-0.6, 0.7) * radius,
                    between(0.15, 0.40) * radius, between(0.07, 0.16) * radius);
            patch.setFill(Color.web("0x6E2A18", between(0.35, 0.6)));
            patch.setRotate(between(-30, 30));
            details.getChildren().add(patch);
        }
        // Crateras com borda clara
        for (int i = 0; i < 9; i++) {
            Circle crater = randomPointInDisk(0.85 * radius, between(0.05, 0.13) * radius);
            crater.setFill(Color.web("0x7A2E1A", 0.7));
            crater.setStroke(Color.web("0xF0A07A", 0.45));
            crater.setStrokeWidth(0.25 * crater.getRadius());
            details.getChildren().add(crater);
        }
        // Calota polar de gelo
        Ellipse polarCap = new Ellipse(-0.05 * radius, -0.92 * radius, 0.42 * radius, 0.16 * radius);
        polarCap.setFill(Color.web("0xF6EDE6", 0.85));
        details.getChildren().add(polarCap);

        Group planet = new Group(
                createAtmosphere(radius, Color.web("0xFF9A6C", 0.22)),
                surface,
                clippedSurface(details, radius, 0),
                createSphereShading(radius, light));
        planet.setTranslateX(x);
        planet.setTranslateY(y);
        return planet;
    }

    /** Planetinha lilás bem distante: só um ponto com volume e atmosfera. */
    private Group createDistantPlanet(double x, double y, double radius) {
        double light = lightAngleAt(x, y);
        Circle surface = new Circle(radius, Color.web("0xB7A3F0"));
        Group planet = new Group(
                createAtmosphere(radius, Color.web("0xC9B6FF", 0.30)),
                surface,
                createSphereShading(radius, light));
        planet.setTranslateX(x);
        planet.setTranslateY(y);
        return planet;
    }

    /** Pedras irregulares que atravessam a tela devagar, girando. */
    private void addAsteroids(int count) {
        double margin = 0.05 * unit();
        for (int i = 0; i < count; i++) {
            double size = between(3, 8) * Math.max(1, scale());
            Polygon rock = new Polygon();
            int numVertices = 7 + RANDOM.nextInt(3);
            for (int v = 0; v < numVertices; v++) {
                double angle = 2 * Math.PI * v / numVertices;
                double r = size * between(0.65, 1.1);
                rock.getPoints().addAll(r * Math.cos(angle), r * Math.sin(angle));
            }
            rock.setFill(new RadialGradient(0, 0, 0.3, 0.3, 0.9, true, CycleMethod.NO_CYCLE,
                    new Stop(0, Color.web("0xA89888")), new Stop(1, Color.web("0x3E352E"))));
            getChildren().add(rock);

            double startY = between(0.40, 0.90) * height;
            TranslateTransition drift = new TranslateTransition(Duration.seconds(between(45, 90)), rock);
            drift.setFromX(-margin);
            drift.setToX(width + margin);
            drift.setFromY(startY);
            drift.setToY(startY + between(-0.15, 0.15) * height);
            drift.setInterpolator(Interpolator.LINEAR);
            drift.setCycleCount(Animation.INDEFINITE);
            animate(drift);
            // Começa cada asteroide num ponto diferente do trajeto
            drift.jumpTo(drift.getCycleDuration().multiply(RANDOM.nextDouble()));

            RotateTransition spin = new RotateTransition(Duration.seconds(between(8, 20)), rock);
            spin.setByAngle(RANDOM.nextBoolean() ? 360 : -360);
            spin.setInterpolator(Interpolator.LINEAR);
            spin.setCycleCount(Animation.INDEFINITE);
            animate(spin);
        }
    }

    /**
     * Recorta os detalhes da superfície no formato do planeta. O desfoque fica num grupo interno
     * para que a borda do planeta continue nítida; o cache evita refazer o desfoque a cada quadro.
     */
    private static Group clippedSurface(Group details, double radius, double blurRadius) {
        if (blurRadius > 0) {
            details.setEffect(new GaussianBlur(blurRadius));
        }
        Group surface = new Group(details);
        surface.setClip(new Circle(radius));
        surface.setCache(true);
        return surface;
    }

    private static Circle randomPointInDisk(double maxDistance, double circleRadius) {
        double angle = RANDOM.nextDouble() * 2 * Math.PI;
        double distance = Math.sqrt(RANDOM.nextDouble()) * maxDistance;
        return new Circle(distance * Math.cos(angle), distance * Math.sin(angle), circleRadius);
    }

}
