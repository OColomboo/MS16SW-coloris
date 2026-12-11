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


package askov.schoolprojects.cg.coloris;


import askov.schoolprojects.cg.coloris.gamelogic.GameLogic;
import askov.schoolprojects.cg.coloris.gamelogic.GameMode;
import askov.schoolprojects.cg.coloris.gamelogic.PieceSequence;
import askov.schoolprojects.cg.coloris.scores.ScoreBoard;
import askov.schoolprojects.cg.coloris.scores.ScoreEntry;
import askov.schoolprojects.cg.coloris.sprites.ControlsPanel;
import askov.schoolprojects.cg.coloris.sprites.CustomBlocksPanel;
import askov.schoolprojects.cg.coloris.sprites.GameFont;
import askov.schoolprojects.cg.coloris.sprites.GameLogo;
import askov.schoolprojects.cg.coloris.sprites.Block;
import askov.schoolprojects.cg.coloris.sprites.GameMenu;
import askov.schoolprojects.cg.coloris.sprites.GameOverLabel;
import askov.schoolprojects.cg.coloris.sprites.LabeledValue;
import askov.schoolprojects.cg.coloris.sprites.MenuOption;
import askov.schoolprojects.cg.coloris.sprites.MusicToggle;
import askov.schoolprojects.cg.coloris.sprites.NameEntryPanel;
import askov.schoolprojects.cg.coloris.sprites.Square;
import askov.schoolprojects.cg.coloris.sprites.SquareMatrix;
import askov.schoolprojects.cg.coloris.sprites.Universe;
import askov.schoolprojects.cg.coloris.sprites.Well;
import askov.schoolprojects.cg.coloris.sprites.RestartButton;
import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Bounds;
import javafx.scene.Cursor;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.effect.DropShadow;
import javafx.event.EventHandler;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCombination;
import javafx.scene.input.KeyEvent;
import javafx.scene.media.Media;
import javafx.scene.media.MediaException;
import javafx.scene.media.MediaPlayer;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.transform.Scale;
import javafx.stage.Stage;
import javafx.util.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.EnumMap;
import java.util.function.Consumer;
import java.util.prefs.BackingStoreException;
import java.util.prefs.Preferences;


/**
 *
 * @author Danijel Askov
 */
public class Coloris extends Application {


    private static final double WIDTH = 700;
    private static final double HEIGHT = 700;
    private static final double BLOCK_SIZE = WIDTH / 28;
    private static final double SQUARE_MATRIX_WIDTH = SquareMatrix.DEFAULT_NUM_COLUMNS * BLOCK_SIZE;
    private static final double SQUARE_MATRIX_HEIGHT = (SquareMatrix.DEFAULT_NUM_ROWS + Block.DEFAULT_NUM_SQUARES) * BLOCK_SIZE;
    private static final double MENU_LOGO_FONT_SIZE = 1.4 * GameLogo.FONT_SIZE;
    private static final double MENU_WIDTH = 1.5 * SQUARE_MATRIX_WIDTH;
    private static final double MENU_HEIGHT = HEIGHT / 3.25;
    private static final Preferences PREFERENCES = Preferences.userNodeForPackage(Coloris.class);
    private static final String CUSTOM_COLORS_KEY = "customBlockColors";
    private static final String SCORE_HISTORY_KEY = "scoreHistory";
    private static final double MAIN_MENU_HEIGHT = HEIGHT / 2.6;
    private static final double NAME_ENTRY_HEIGHT = 130;
    private static final double CONTROLS_WIDTH = 520;
    private static final double CONTROLS_HEIGHT = 420;


    private final Universe universe = new Universe(WIDTH, HEIGHT);
    private Well well;


    private Block fallingBlock;
    private Block nextBlock;


    private Group root;
    private Group viewportRoot;
    private Group scaledContent;
    private final Scale viewportScale = new Scale(1, 1, 0, 0);
    private Rectangle fullScreenBackground;
    private Stage primaryStage;


    private GameLogic gameLogic;
    private AnimationTimer animationTimer;


    private boolean paused = false;
    private Text pauseText;


    private NameEntryPanel nameEntryPanel;
    private EventHandler<KeyEvent> nameEntryKeyFilter;
    private Scene nameEntryScene;


    private Scene scene;


    private GameMenu mainMenu;
    private ControlsPanel controlsPanel;
    private CustomBlocksPanel customBlocksPanel;
    private boolean musicMuted;

    private MediaPlayer mediaPlayer;

    private PlayerSession playerSession;
    private LabeledValue scoreValue;
    private LabeledValue levelValue;

    private boolean versusMode;
    private PlayerSession playerOneSession;
    private PlayerSession playerTwoSession;

    private enum CurrentMode { SOLO, VERSUS }
    private CurrentMode currentMode = CurrentMode.SOLO;
    private boolean versusGameEnded;

    private double logicalWidth = WIDTH;
    private double logicalHeight = HEIGHT;


    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        loadCustomBlockColors();
        mainMenu = new GameMenu(MENU_WIDTH, MAIN_MENU_HEIGHT,
                new MenuOption("PLAY", this::startGame),
                new MenuOption("2 PLAYERS", this::startVersusGame),
                new MenuOption("CONTROLS", this::showControls),
                new MenuOption("CUSTOM BLOCKS", this::showCustomBlocks),
                new MenuOption("SCORES", this::showScores),
                new MenuOption("EXIT", Platform::exit));
        controlsPanel = new ControlsPanel(MENU_WIDTH, CONTROLS_HEIGHT, this::showMainMenu);


        viewportRoot = new Group();
        fullScreenBackground = new Rectangle();
        fullScreenBackground.setFill(Color.BLACK);
        scaledContent = new Group();
        // A escala parte do canto (0,0); o deslocamento calculado em updateViewportScale() centraliza o conteúdo
        scaledContent.getTransforms().add(viewportScale);
        // Mostra só a área de 700x650 do jogo, como na janela, mesmo quando a tela cheia tem sobras
        scaledContent.setClip(new Rectangle(WIDTH, HEIGHT));
        viewportRoot.getChildren().addAll(fullScreenBackground, universe, scaledContent);


        scene = new Scene(viewportRoot, WIDTH, HEIGHT);

        primaryStage.setTitle("Coloris");
        primaryStage.setScene(scene);
        primaryStage.setWidth(WIDTH);
        primaryStage.setHeight(HEIGHT);
        primaryStage.sizeToScene();
        primaryStage.setResizable(false);
        primaryStage.setFullScreenExitKeyCombination(KeyCombination.NO_MATCH);

        scene.widthProperty().addListener((observable, oldValue, newValue) -> updateViewportScale());
        scene.heightProperty().addListener((observable, oldValue, newValue) -> updateViewportScale());

        updateViewportScale();

        animationTimer = new AnimationTimer() {
            @Override
            public void handle(long currentNanoTime) {
                update();
            }
        };


        mediaPlayer = createMediaPlayer();


        showMainMenu();


        primaryStage.show();
    }


    private void updateViewportScale() {
        if (scene == null) {
            return;
        }

        double sceneWidth = scene.getWidth();
        double sceneHeight = scene.getHeight();


        fullScreenBackground.setWidth(sceneWidth);
        fullScreenBackground.setHeight(sceneHeight);
        universe.resizeTo(sceneWidth, sceneHeight);


        scaledContent.setClip(new Rectangle(logicalWidth, logicalHeight));

        double scale = Math.min(sceneWidth / logicalWidth, sceneHeight / logicalHeight);
        viewportScale.setX(scale);
        viewportScale.setY(scale);
        scaledContent.setTranslateX((sceneWidth - logicalWidth * scale) / 2.0);
        scaledContent.setTranslateY((sceneHeight - logicalHeight * scale) / 2.0);
    }


    private void setSceneContent(Group content) {
        root = content;
        scaledContent.getChildren().setAll(root);
        updateViewportScale();
    }


    private void showMainMenu() {
        versusMode = false;
        currentMode = CurrentMode.SOLO;
        logicalWidth = WIDTH;
        logicalHeight = HEIGHT;
        if (!primaryStage.isFullScreen()) {
            primaryStage.setWidth(WIDTH);
            primaryStage.setHeight(HEIGHT);
            primaryStage.sizeToScene();
        }
        updateViewportScale();
        universe.showLevel(1); // o menu usa o céu estrelado do nível 1
        showMenuScreen(mainMenu);
        playMusic();
    }


    private void showControls() {
        showMenuScreen(controlsPanel);
    }


    private void showCustomBlocks() {
        customBlocksPanel = new CustomBlocksPanel(
                MENU_WIDTH,
                MENU_HEIGHT,
                Square.getActiveSquareColors(),
                this::saveCustomBlockColors);
        showMenuScreen(customBlocksPanel);
    }


    private void saveCustomBlockColors() {
        Square.SquareColor[] colors = customBlocksPanel.getSelectedColors();
        Square.setActiveSquareColors(colors);
        PREFERENCES.put(CUSTOM_COLORS_KEY, String.join(",", Arrays.stream(colors)
                .map(Enum::name)
                .toList()));
        try {
            PREFERENCES.flush();
        } catch (BackingStoreException exception) {
            System.err.println("Could not persist the custom block colors: " + exception.getMessage());
        }
        showMainMenu();
    }


    private static void loadCustomBlockColors() {
        String savedColors = PREFERENCES.get(CUSTOM_COLORS_KEY, "");
        if (savedColors.isBlank()) {
            return;
        }


        String[] names = savedColors.split(",");
        if (names.length != 5) {
            return;
        }


        try {
            Square.SquareColor[] colors = Arrays.stream(names)
                    .map(Square.SquareColor::valueOf)
                    .toArray(Square.SquareColor[]::new);
            Square.setActiveSquareColors(colors);
        } catch (IllegalArgumentException exception) {
            // Ignore outdated or invalid preferences and keep the default palette.
        }
    }


    private void showMenuScreen(GameMenu menu) {
        GameLogo gameLogo = new GameLogo(GameLogo.Orientation.HORIZONTAL, MENU_LOGO_FONT_SIZE);
        Group colorStrip = createColorStrip((int) Math.round(gameLogo.getWidth() / BLOCK_SIZE));


        gameLogo.setTranslateX(-gameLogo.getBoundsInLocal().getMinX() + (WIDTH - gameLogo.getWidth()) / 2);
        gameLogo.setTranslateY(-gameLogo.getBoundsInLocal().getMinY() + 0.06 * HEIGHT);


        colorStrip.setTranslateX((WIDTH - colorStrip.getBoundsInLocal().getWidth()) / 2);
        colorStrip.setTranslateY(gameLogo.getBoundsInParent().getMaxY() + BLOCK_SIZE / 2);


        menu.setTranslateX((WIDTH - menu.getWidth()) / 2);
        menu.setTranslateY(colorStrip.getBoundsInParent().getMaxY() + (HEIGHT - colorStrip.getBoundsInParent().getMaxY() - menu.getHeight()) / 2);


        root = new Group();
        root.getChildren().addAll(gameLogo, colorStrip, menu, createMusicToggle());
        setSceneContent(root);


        scene.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.F) {
                primaryStage.setFullScreen(!primaryStage.isFullScreen());
                return;
            }


            switch (event.getCode()) {
                case UP -> menu.selectPrevious();
                case DOWN -> menu.selectNext();
                case ENTER, SPACE -> menu.chooseSelected();
                case ESCAPE -> {
                    if (menu != mainMenu) {
                        showMainMenu();
                    }
                }
                default -> {
                }
            }
        });
    }


    private static Group createColorStrip(int numSquares) {
        Group colorStrip = new Group();
        for (int i = 0; i < numSquares; i++) {
            Square square = new Square(BLOCK_SIZE, BLOCK_SIZE, Square.SquareColor.randomSquareColor(false));
            square.setTranslateX(i * BLOCK_SIZE);
            square.update();
            colorStrip.getChildren().add(square);
        }
        return colorStrip;
    }


    private static MediaPlayer createMediaPlayer() {
        try {
            Media media = new Media(Thread.currentThread().getContextClassLoader().getResource("music/music.mp3").toExternalForm());
            MediaPlayer player = new MediaPlayer(media);
            player.setOnEndOfMedia(() -> {
                player.seek(Duration.ZERO);
                player.play();
            });
            return player;
        } catch (MediaException exception) {
            System.err.println("Music disabled, could not create the media player: " + exception.getMessage());
            return null;
        }
    }


    private void playMusic() {
        if (mediaPlayer != null) {
            mediaPlayer.play();
        }
    }


    private void pauseMusic() {
        if (mediaPlayer != null) {
            mediaPlayer.pause();
        }
    }


    private void stopMusic() {
        if (mediaPlayer != null) {
            mediaPlayer.stop();
        }
    }


    private MusicToggle createMusicToggle() {
        MusicToggle toggle = new MusicToggle(musicMuted, muted -> {
            musicMuted = muted;
            if (mediaPlayer != null) {
                mediaPlayer.setMute(muted);
            }
        });
        toggle.setTranslateX(logicalWidth - toggle.getWidth() - 14);
        toggle.setTranslateY(logicalHeight - toggle.getHeight() - 12);
        return toggle;
    }


    private RestartButton createRestartButton(MusicToggle musicToggle) {
        RestartButton button = new RestartButton(musicToggle.getWidth() * 0.8, musicToggle.getHeight(), this::restartGame);
        button.setTranslateX(musicToggle.getTranslateX() - button.getWidth() - 10);
        button.setTranslateY(musicToggle.getTranslateY());
        return button;
    }


    private Group createBackToMenuButton(MusicToggle musicToggle) {
        double width = musicToggle.getWidth();
        double height = musicToggle.getHeight();

        Text label = new Text("MENU");
        label.setFont(new GameFont(GameFont.FontType.MAIN_GAME_FONT, 20).getFont());
        label.setFill(Color.web("0xEEEE00"));
        Bounds labelBounds = label.getBoundsInLocal();

        Rectangle background = new Rectangle(width, height);
        background.setArcWidth(10);
        background.setArcHeight(10);
        background.setFill(Color.web("0x111100"));
        background.setStroke(Color.web("0xEEEE00"));
        background.setStrokeWidth(2);

        label.setTranslateX((width - labelBounds.getWidth()) / 2 - labelBounds.getMinX());
        label.setTranslateY((height - labelBounds.getHeight()) / 2 - labelBounds.getMinY());

        Group button = new Group(background, label);
        button.setTranslateX(musicToggle.getTranslateX());
        button.setTranslateY(musicToggle.getTranslateY() - height - 8);
        button.setCursor(Cursor.HAND);
        button.setOnMouseEntered(event -> background.setFill(Color.web("0x333300")));
        button.setOnMouseExited(event -> background.setFill(Color.web("0x111100")));
        button.setOnMouseClicked(event -> backToMainMenu());
        return button;
    }


    private void backToMainMenu() {
        savePendingScore();
        paused = false;
        animationTimer.stop();
        showMainMenu();
    }


    private void restartGame() {
        savePendingScore();
        paused = false;
        animationTimer.stop();
        stopMusic();
        if (currentMode == CurrentMode.VERSUS) {
            startVersusGame();
        } else {
            startGame();
        }
    }


    private void startGame() {
        currentMode = CurrentMode.SOLO;
        versusMode = false;
        playerSession = PlayerSession.create(WIDTH, HEIGHT, BLOCK_SIZE, null);
        well = playerSession.getWell();
        fallingBlock = playerSession.getFallingBlock();
        nextBlock = playerSession.getNextBlock();
        gameLogic = playerSession.getGameLogic();
        scoreValue = playerSession.getScore();
        levelValue = playerSession.getLevel();

        root = new Group();
        root.getChildren().add(well);

        GameLogo gameLogo = new GameLogo();
        gameLogo.setTranslateX(-gameLogo.getWidth() / 2 + 0.50 * well.getTranslateX());
        gameLogo.setTranslateY(nextBlock.getTranslateY() + nextBlock.getHeight() + GameLogo.FONT_SIZE + 10);

        root.getChildren().addAll(nextBlock, gameLogo);

        pauseText = new Text("PAUSED");
        pauseText.setFont(new GameFont(GameFont.FontType.MAIN_GAME_FONT, 34).getFont());
        pauseText.setFill(Color.web("0xEEEE00"));
        pauseText.setVisible(false);
        pauseText.setTranslateX(-pauseText.getBoundsInParent().getWidth() / 2 + WIDTH / 3.);
        pauseText.setTranslateY(-pauseText.getBoundsInParent().getHeight() / 2 + 0.20 * well.getSquareMatrix().getHeight());
        root.getChildren().add(pauseText);

        root.getChildren().addAll(scoreValue, levelValue);
        MusicToggle musicToggle = createMusicToggle();
        root.getChildren().addAll(musicToggle, createRestartButton(musicToggle), createBackToMenuButton(musicToggle));

        setSceneContent(root);
        scene.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.F) {
                primaryStage.setFullScreen(!primaryStage.isFullScreen());
                return;
            }

            if (fallingBlock != null) {
                switch (event.getCode()) {
                    case UP -> {
                        if (!paused && !gameLogic.isGameOver()) {
                            gameLogic.reorderFallingBlockSquares();
                        }
                    }
                    case DOWN -> {
                        if (!paused && !gameLogic.isGameOver()) {
                            gameLogic.speedUpFallingBlock();
                        }
                    }
                    case C -> {
                        if (!paused && !gameLogic.isGameOver()) {
                            gameLogic.swapFallingBlockWithNextBlock();
                        }
                    }
                    case LEFT -> {
                        if (!paused && !gameLogic.isGameOver()) {
                            gameLogic.moveFallingBlockHorizontally(GameLogic.MoveDirection.LEFT);
                        }
                    }
                    case RIGHT -> {
                        if (!paused && !gameLogic.isGameOver()) {
                            gameLogic.moveFallingBlockHorizontally(GameLogic.MoveDirection.RIGHT);
                        }
                    }
                    case P -> togglePause();
                    case ESCAPE -> backToMainMenu();
                    default -> {
                    }
                }
            }
        });

        animationTimer.start();
        playMusic();
    }


    private void togglePause() {
        if (gameLogic == null || gameLogic.isGameOver() || gameLogic.isGameWon()) {
            return;
        }


        if (paused) {
            paused = false;
            pauseText.setVisible(false);
            animationTimer.start();
            playMusic();
        } else {
            paused = true;
            pauseText.setVisible(true);
            animationTimer.stop();
            pauseMusic();
        }
    }


    private void update() {
        if (paused) {
            return;
        }

        if (versusMode) {
            updateVersus();
            return;
        }

        // Troca o cenário de fundo quando o jogador sobe de nível
        universe.showLevel(levelValue.getValue());


        if (gameLogic.isGameWon()) {
            well.update();


            animationTimer.stop();
            stopMusic();


            // Faixa escura translúcida atrás do texto, para dar contraste
            Rectangle banner = new Rectangle(WIDTH, 140);
            banner.setFill(Color.rgb(0, 0, 0, 0.75));
            banner.setTranslateY(HEIGHT / 2. - banner.getHeight() / 2);


            // Texto dourado, grande, com contorno e sombra
            Text winLabel = new Text("YOU WIN!");
            winLabel.setFont(Font.font("Arial", FontWeight.EXTRA_BOLD, 96));
            winLabel.setFill(Color.GOLD);
            winLabel.setStroke(Color.web("0x8B4500"));
            winLabel.setStrokeWidth(3);
            winLabel.setEffect(new DropShadow(15, Color.BLACK));


            root.getChildren().addAll(banner, winLabel);


            // Centraliza o texto no centro da janela (horizontal e vertical)
            Bounds bounds = winLabel.getBoundsInLocal();
            winLabel.setTranslateX(logicalWidth / 2. - (bounds.getMinX() + bounds.getWidth() / 2));
            winLabel.setTranslateY(HEIGHT / 2. - (bounds.getMinY() + bounds.getHeight() / 2));


            showNameEntry();
            return;
        }

        if (gameLogic.isGameOver()) {
            well.update();

            animationTimer.stop();
            scene.setOnKeyPressed(event -> {
                if (event.getCode() == KeyCode.F) {
                    primaryStage.setFullScreen(!primaryStage.isFullScreen());
                } else if (event.getCode() == KeyCode.ESCAPE) {
                    backToMainMenu();
                }
            });
            stopMusic();

            GameOverLabel gameOverLabel = new GameOverLabel();
            root.getChildren().add(gameOverLabel);

            gameOverLabel.setTranslateX(-gameOverLabel.getBoundsInParent().getWidth() / 2 + WIDTH / 3.);
            gameOverLabel.setTranslateY(-gameOverLabel.getBoundsInParent().getHeight() / 2 + 0.20 * well.getSquareMatrix().getHeight());

            showNameEntry();
            return;
        }

        if (!gameLogic.squareDestruction()) {
            gameLogic.moveFallingBlockVertically();
            gameLogic.checkCollision();

            gameLogic.destroyAdjacentSquares();

            fallingBlock.update();
            nextBlock.update();
        }
        well.update();
    }


    private void showNameEntry() {
        NameEntryPanel panel = new NameEntryPanel(SQUARE_MATRIX_WIDTH, NAME_ENTRY_HEIGHT);
        panel.setTranslateX(well.getTranslateX() + (well.getWidth() - panel.getWidth()) / 2);
        panel.setTranslateY(HEIGHT / 2. + 80);
        nameEntryPanel = panel;
        root.getChildren().add(panel);

        nameEntryKeyFilter = event -> {
            event.consume();
            KeyCode code = event.getCode();
            if (code.isLetterKey()) {
                panel.typeLetter(code.getName().charAt(0));
                return;
            }
            switch (code) {
                case UP -> panel.nextLetter();
                case DOWN -> panel.previousLetter();
                case LEFT -> panel.moveLeft();
                case RIGHT -> panel.moveRight();
                case ENTER -> confirmNameEntry();
                case ESCAPE -> backToMainMenu();
                default -> {
                }
            }
        };
        nameEntryScene = scene;
        nameEntryScene.addEventFilter(KeyEvent.KEY_PRESSED, nameEntryKeyFilter);
    }


    private void confirmNameEntry() {
        if (nameEntryPanel == null) {
            return;
        }
        int savedIndex = saveScore(nameEntryPanel.getName());
        closeNameEntry();
        showScores(savedIndex);
    }


    private void savePendingScore() {
        if (currentMode == CurrentMode.VERSUS || nameEntryPanel == null) {
            return;
        }
        saveScore(nameEntryPanel.getName());
        closeNameEntry();
    }


    private void closeNameEntry() {
        nameEntryPanel = null;
        if (nameEntryKeyFilter != null) {
            nameEntryScene.removeEventFilter(KeyEvent.KEY_PRESSED, nameEntryKeyFilter);
            nameEntryKeyFilter = null;
            nameEntryScene = null;
        }
    }


    private static List<ScoreEntry> loadScoreEntries() {
        return ScoreBoard.parse(PREFERENCES.get(SCORE_HISTORY_KEY, ""));
    }


    private int saveScore(String name) {
        List<ScoreEntry> entries = loadScoreEntries();
        int index = ScoreBoard.insert(entries, new ScoreEntry(name, levelValue.getValue(), scoreValue.getValue()));
        PREFERENCES.put(SCORE_HISTORY_KEY, ScoreBoard.serialize(entries));
        try {
            PREFERENCES.flush();
        } catch (BackingStoreException exception) {
            System.err.println("Could not persist the score history: " + exception.getMessage());
        }
        return index;
    }


    private void centerText(Text text, double top) {
        Bounds bounds = text.getBoundsInLocal();
        text.setTranslateX((WIDTH - bounds.getWidth()) / 2 - bounds.getMinX());
        text.setTranslateY(top - bounds.getMinY());
    }


    private void showScores() {
        showScores(-1);
    }


    private void showScores(int highlightedIndex) {
        GameLogo gameLogo = new GameLogo(GameLogo.Orientation.HORIZONTAL, MENU_LOGO_FONT_SIZE);
        gameLogo.setTranslateX(-gameLogo.getBoundsInLocal().getMinX() + (WIDTH - gameLogo.getWidth()) / 2);
        gameLogo.setTranslateY(-gameLogo.getBoundsInLocal().getMinY() + 0.06 * HEIGHT);

        Text title = new Text("HIGH SCORES");
        title.setFont(new GameFont(GameFont.FontType.MAIN_GAME_FONT, 28).getFont());
        title.setFill(Color.web("0xEEEE00"));
        centerText(title, gameLogo.getBoundsInParent().getMaxY() + 30);

        Group content = new Group(gameLogo, title);

        Font rowFont = new GameFont(GameFont.FontType.MAIN_GAME_FONT, 20).getFont();
        List<ScoreEntry> entries = loadScoreEntries();
        List<String> rows = new ArrayList<>();
        for (int i = 0; i < entries.size(); i++) {
            ScoreEntry entry = entries.get(i);
            rows.add(String.format("%2d.  %s   LEVEL %d  -  %d PTS", i + 1, entry.name(), entry.level(), entry.score()));
        }
        if (rows.isEmpty()) {
            rows.add("NO SCORES YET");
        }

        double rowTop = title.getBoundsInParent().getMaxY() + 25;
        for (int i = 0; i < rows.size(); i++) {
            Text row = new Text(rows.get(i));
            row.setFont(rowFont);
            row.setFill(i == highlightedIndex ? Color.web("0xEEEE00") : Color.WHITE);
            centerText(row, rowTop);
            rowTop = row.getBoundsInParent().getMaxY() + 6;
            content.getChildren().add(row);
        }

        Text hint = new Text("ESC - BACK");
        hint.setFont(new GameFont(GameFont.FontType.MAIN_GAME_FONT, 16).getFont());
        hint.setFill(Color.GRAY);
        centerText(hint, HEIGHT - 40);

        content.getChildren().addAll(hint, createMusicToggle());
        setSceneContent(content);

        scene.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.F) {
                primaryStage.setFullScreen(!primaryStage.isFullScreen());
                return;
            }
            switch (event.getCode()) {
                case ESCAPE, ENTER, SPACE -> showMainMenu();
                default -> {
                }
            }
        });
    }


    @Override
    public void stop() {
        savePendingScore();
    }


    public static void main(String[] args) {
        launch(args);
    }


    private void startVersusGame() {
        versusMode = true;
        currentMode = CurrentMode.VERSUS;
        versusGameEnded = false;
        logicalWidth = 1000;
        logicalHeight = 700;

        if (!primaryStage.isFullScreen()) {
            primaryStage.setWidth(logicalWidth);
            primaryStage.setHeight(logicalHeight);
            primaryStage.sizeToScene();
        }

        long seed = System.nanoTime();
        playerOneSession = PlayerSession.create(logicalWidth, logicalHeight, BLOCK_SIZE, "P1", GameMode.VERSUS, "P1");
        playerTwoSession = PlayerSession.create(logicalWidth, logicalHeight, BLOCK_SIZE, "P2", GameMode.VERSUS, "P2");

        playerOneSession.getGameLogic().initPieces(new PieceSequence(seed));
        playerTwoSession.getGameLogic().initPieces(new PieceSequence(seed));

        root = new Group();

        double p1X = 70;
        double p2X = logicalWidth - 70 - playerTwoSession.getWell().getWidth();
        playerOneSession.getWell().setTranslateX(p1X);
        playerOneSession.getWell().setTranslateY(50);
        playerTwoSession.getWell().setTranslateX(p2X);
        playerTwoSession.getWell().setTranslateY(50);

        Block p1Next = playerOneSession.getNextBlock();
        Block p2Next = playerTwoSession.getNextBlock();
        p1Next.setTranslateX(p1X + playerOneSession.getWell().getWidth() + 18);
        p1Next.setTranslateY(260);
        p2Next.setTranslateX(p2X - p2Next.getWidth() - 18);
        p2Next.setTranslateY(260);

        Text p1Label = new Text("PLAYER 1");
        p1Label.setFont(new GameFont(GameFont.FontType.MAIN_GAME_FONT, 24).getFont());
        p1Label.setFill(Color.web("0x00AADD"));
        p1Label.setTranslateX(p1X + (playerOneSession.getWell().getWidth() - p1Label.getLayoutBounds().getWidth()) / 2);
        double wellsTranslateY = playerOneSession.getWell().getTranslateY();
        p1Label.setTranslateY(wellsTranslateY - p1Label.getLayoutBounds().getHeight() - 8);

        Text p2Label = new Text("PLAYER 2");
        p2Label.setFont(new GameFont(GameFont.FontType.MAIN_GAME_FONT, 24).getFont());
        p2Label.setFill(Color.web("0xFF7700"));
        p2Label.setTranslateX(p2X + (playerTwoSession.getWell().getWidth() - p2Label.getLayoutBounds().getWidth()) / 2);
        p2Label.setTranslateY(wellsTranslateY - p2Label.getLayoutBounds().getHeight() - 8);

        GameLogo logo = new GameLogo(GameLogo.Orientation.HORIZONTAL, 42);
        logo.setTranslateX((logicalWidth - logo.getWidth()) / 2);
        logo.setTranslateY(45);

        LabeledValue p1Score = playerOneSession.getScore();
        p1Score.setTranslateX((logicalWidth - p1Score.getWidth()) / 2);
        p1Score.setTranslateY(150);
        LabeledValue p2Score = playerTwoSession.getScore();
        p2Score.setTranslateX((logicalWidth - p2Score.getWidth()) / 2);
        p2Score.setTranslateY(p1Score.getTranslateY() + p1Score.getHeight() + 12);

        pauseText = new Text("PAUSED");
        pauseText.setFont(new GameFont(GameFont.FontType.MAIN_GAME_FONT, 34).getFont());
        pauseText.setFill(Color.web("0xEEEE00"));
        pauseText.setVisible(false);
        pauseText.setTranslateX((logicalWidth - pauseText.getLayoutBounds().getWidth()) / 2);
        pauseText.setTranslateY(logicalHeight / 2.);

        root.getChildren().addAll(playerOneSession.getWell(), playerTwoSession.getWell(),
                p1Next, p2Next, logo, p1Label, p2Label, p1Score, p2Score, pauseText);

        MusicToggle musicToggle = createMusicToggle();
        RestartButton restartButton = createRestartButton(musicToggle);
        Group menuButton = createBackToMenuButton(musicToggle);

        double controlsY = p2Score.getTranslateY() + p2Score.getHeight() + 12;
        double controlsGap = 10;
        double controlsWidth = restartButton.getWidth() + controlsGap + menuButton.getLayoutBounds().getWidth();
        double controlsCenterX = logicalWidth / 2.0;

        restartButton.setTranslateX(controlsCenterX - controlsWidth / 2);
        restartButton.setTranslateY(controlsY);
        menuButton.setTranslateX(controlsCenterX - controlsWidth / 2 + restartButton.getWidth() + controlsGap);
        menuButton.setTranslateY(controlsY);
        musicToggle.setTranslateX(controlsCenterX - musicToggle.getWidth() / 2);
        musicToggle.setTranslateY(controlsY + restartButton.getHeight() + 8);

        root.getChildren().addAll(musicToggle, restartButton, menuButton);

        universe.showLevel(1);
        updateViewportScale();
        setSceneContent(root);

        Map<KeyCode, Consumer<PlayerSession>> playerOneActions = new EnumMap<>(KeyCode.class);
        playerOneActions.put(KeyCode.A, session -> session.getGameLogic().moveFallingBlockHorizontally(GameLogic.MoveDirection.LEFT));
        playerOneActions.put(KeyCode.D, session -> session.getGameLogic().moveFallingBlockHorizontally(GameLogic.MoveDirection.RIGHT));
        playerOneActions.put(KeyCode.W, session -> session.getGameLogic().reorderFallingBlockSquares());
        playerOneActions.put(KeyCode.S, session -> session.getGameLogic().speedUpFallingBlock());
        playerOneActions.put(KeyCode.Q, session -> session.getGameLogic().swapFallingBlockWithNextBlock());

        Map<KeyCode, Consumer<PlayerSession>> playerTwoActions = new EnumMap<>(KeyCode.class);
        playerTwoActions.put(KeyCode.LEFT, session -> session.getGameLogic().moveFallingBlockHorizontally(GameLogic.MoveDirection.LEFT));
        playerTwoActions.put(KeyCode.RIGHT, session -> session.getGameLogic().moveFallingBlockHorizontally(GameLogic.MoveDirection.RIGHT));
        playerTwoActions.put(KeyCode.UP, session -> session.getGameLogic().reorderFallingBlockSquares());
        playerTwoActions.put(KeyCode.DOWN, session -> session.getGameLogic().speedUpFallingBlock());
        playerTwoActions.put(KeyCode.SHIFT, session -> session.getGameLogic().swapFallingBlockWithNextBlock());

        scene.setOnKeyPressed(event -> {
            KeyCode code = event.getCode();
            if (code == KeyCode.F) {
                primaryStage.setFullScreen(!primaryStage.isFullScreen());
                updateViewportScale();
                return;
            }
            if (code == KeyCode.P) {
                togglePause();
                return;
            }
            if (code == KeyCode.ESCAPE) {
                backToMainMenu();
                return;
            }
            if (!paused) {
                Consumer<PlayerSession> p1Action = playerOneActions.get(code);
                if (p1Action != null) {
                    p1Action.accept(playerOneSession);
                }
                Consumer<PlayerSession> p2Action = playerTwoActions.get(code);
                if (p2Action != null) {
                    p2Action.accept(playerTwoSession);
                }
            }
        });

        animationTimer.start();
        playMusic();
    }


    private void updateVersus() {
        universe.showLevel(1);

        PlayerSession[] sessions = {playerOneSession, playerTwoSession};
        for (PlayerSession session : sessions) {
            GameLogic logic = session.getGameLogic();
            if (!logic.squareDestruction()) {
                logic.moveFallingBlockVertically();
                logic.checkCollision();
                logic.destroyAdjacentSquares();
            }
            session.getFallingBlock().update();
            session.getNextBlock().update();
            session.getWell().update();
        }

        boolean p1Over = playerOneSession.getGameLogic().isGameOver();
        boolean p2Over = playerTwoSession.getGameLogic().isGameOver();
        if (!versusGameEnded && (p1Over || p2Over)) {
            versusGameEnded = true;
            animationTimer.stop();
            stopMusic();

            int p1Score = playerOneSession.getScore().getValue();
            int p2Score = playerTwoSession.getScore().getValue();
            String winner;
            if (p1Over && p2Over) {
                if (p1Score > p2Score) {
                    winner = "PLAYER 1 WINS";
                } else if (p2Score > p1Score) {
                    winner = "PLAYER 2 WINS";
                } else {
                    winner = "DRAW";
                }
            } else if (p1Over) {
                winner = "PLAYER 2 WINS";
            } else {
                winner = "PLAYER 1 WINS";
            }

            Rectangle banner = new Rectangle(logicalWidth, 170);
            banner.setFill(Color.rgb(0, 0, 0, 0.92));
            banner.setTranslateY(logicalHeight / 2.0 - banner.getHeight() / 2.0);

            Text winLabel = new Text(winner);
            winLabel.setFont(new GameFont(GameFont.FontType.MAIN_GAME_FONT, 52).getFont());
            winLabel.setFill("PLAYER 1 WINS".equals(winner)
                    ? Color.web("0x00AADD")
                    : "PLAYER 2 WINS".equals(winner)
                            ? Color.web("0xFF7700")
                            : Color.web("0xEEEE00"));
            winLabel.setStroke(Color.web("0x8B4500"));
            winLabel.setStrokeWidth(2);

            Text finalScores = new Text("P1 " + String.format("%06d", p1Score) + "   P2 " + String.format("%06d", p2Score));
            finalScores.setFont(new GameFont(GameFont.FontType.SEGMENTED_DISPLAY, 42).getFont());
            finalScores.setFill(Color.web("0xEEEE00"));

            root.getChildren().addAll(banner, winLabel, finalScores);

            Bounds titleBounds = winLabel.getBoundsInLocal();
            double titleCenterY = logicalHeight / 2.0 - 28;
            winLabel.setTranslateX(logicalWidth / 2.0 - (titleBounds.getMinX() + titleBounds.getWidth() / 2.0));
            winLabel.setTranslateY(titleCenterY - (titleBounds.getMinY() + titleBounds.getHeight() / 2.0));

            Bounds scoreBounds = finalScores.getBoundsInLocal();
            double scoreCenterY = titleCenterY + 20 + titleBounds.getHeight() / 2.0 + scoreBounds.getHeight() / 2.0;
            finalScores.setTranslateX(logicalWidth / 2.0 - (scoreBounds.getMinX() + scoreBounds.getWidth() / 2.0));
            finalScores.setTranslateY(scoreCenterY - (scoreBounds.getMinY() + scoreBounds.getHeight() / 2.0));

            scene.setOnKeyPressed(event -> {
                if (event.getCode() == KeyCode.F) {
                    primaryStage.setFullScreen(!primaryStage.isFullScreen());
                } else if (event.getCode() == KeyCode.ESCAPE) {
                    backToMainMenu();
                }
            });
        }
    }
}