package cs151.manager.menu;

import cs151.ui.Zine;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.PauseTransition;
import javafx.animation.SequentialTransition;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.control.OverrunStyle;
import javafx.scene.effect.BlendMode;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;
import javafx.util.Duration;

public final class MainMenuView extends Pane {
    public static final String BLACKJACK_ID = "blackjack";
    public static final String SNAKE_ID = "snake";
    public static final String CONNECT_FOUR_ID = "connect-four";

    private static final double CONTENT_HEIGHT = Zine.PAGE_HEIGHT - ToolbarView.HEIGHT;
    private static final double CARD_WIDTH = 348;
    private static final double CARD_HEIGHT = 434;
    private static final double TILE_WIDTH = 230;
    private static final double TILE_HEIGHT = 205;
    private static final double TILE_GAP = 24;
    private static final Interpolator EASE_IN = Interpolator.SPLINE(0.32, 0, 0.67, 0);
    private static final Interpolator EASE_OUT = Interpolator.SPLINE(0.33, 1, 0.68, 1);

    private final VBox scoreRows = new VBox();
    private final CompactStamp scoresStamp = new CompactStamp("scores-stamp", "UNREADABLE", false);
    private final Map<String, Button> gameButtons = new LinkedHashMap<>();
    private final Map<String, CompactStamp> tileStamps = new LinkedHashMap<>();
    private final List<Node> entranceTiles = new ArrayList<>();
    private final List<Runnable> tileMotionSyncs = new ArrayList<>();
    private final Map<Node, Double> restEntranceOpacity = new LinkedHashMap<>();
    private Pane scoresCardWrap;
    private Rectangle scoresHighlight;
    private Timeline entranceAnimation;
    private Consumer<String> onGameSelected = gameId -> {};

    public record ScoreRow(String player, String gameTitle, int score) {
    }

    public MainMenuView() {
        setId("main-menu");
        fix(this, Zine.PAGE_WIDTH, CONTENT_HEIGHT);
        buildScoresCard();
        buildTilesGrid();
        setScores(List.of());
    }

    public void setOnGameSelected(Consumer<String> handler) {
        this.onGameSelected = handler == null ? gameId -> {} : handler;
    }

    public void setScores(List<ScoreRow> rows) {
        scoresStamp.hide();
        scoreRows.getChildren().clear();
        for (int i = 0; i < 5; i++) {
            int rank = i + 1;
            if (i < rows.size()) {
                scoreRows.getChildren().add(filledRow(rank, rows.get(i), i == 4));
            } else {
                scoreRows.getChildren().add(emptyRow(rank));
            }
        }
    }

    public void showScoresError(String reason) {
        setScores(List.of());
        scoresStamp.slam(reason, false);
    }

    public void showTileNotice(String gameId, String reason) {
        CompactStamp stamp = tileStamps.get(gameId);
        if (stamp != null) {
            stamp.slam(reason, true);
        }
    }

    public Button getGameButton(String gameId) {
        return gameButtons.get(gameId);
    }

    public void playEntrance(double delayMs) {
        stopEntrance();
        applyCss();
        layout();

        restEntranceOpacity.clear();
        double cardOpacity = scoresCardWrap.getOpacity();
        restEntranceOpacity.put(scoresCardWrap, cardOpacity);

        List<KeyFrame> frames = new ArrayList<>();

        scoresCardWrap.setOpacity(0);
        scoresCardWrap.setTranslateY(16);
        if (delayMs > 0) {
            frames.add(new KeyFrame(Duration.millis(delayMs),
                    new KeyValue(scoresCardWrap.opacityProperty(), 0),
                    new KeyValue(scoresCardWrap.translateYProperty(), 16)));
        }
        frames.add(new KeyFrame(Duration.millis(delayMs + 190),
                new KeyValue(scoresCardWrap.opacityProperty(), cardOpacity, EASE_OUT),
                new KeyValue(scoresCardWrap.translateYProperty(), 0, EASE_OUT)));

        Rectangle hlClip = new Rectangle(0, -4, 0, scoresHighlight.getHeight() + 8);
        scoresHighlight.setClip(hlClip);
        double hlStart = delayMs + 95;
        frames.add(new KeyFrame(Duration.millis(hlStart),
                new KeyValue(hlClip.widthProperty(), 0)));
        frames.add(new KeyFrame(Duration.millis(hlStart + 185),
                new KeyValue(hlClip.widthProperty(), scoresHighlight.getWidth(), EASE_OUT)));

        for (int i = 0; i < entranceTiles.size(); i++) {
            Node tile = entranceTiles.get(i);
            double tileOpacity = tile.getOpacity();
            restEntranceOpacity.put(tile, tileOpacity);
            tile.setOpacity(0);
            tile.setTranslateY(16);
            double start = delayMs + 30 + i * 38;
            frames.add(new KeyFrame(Duration.millis(start),
                    new KeyValue(tile.opacityProperty(), 0),
                    new KeyValue(tile.translateYProperty(), 16)));
            frames.add(new KeyFrame(Duration.millis(start + 180),
                    new KeyValue(tile.opacityProperty(), tileOpacity, EASE_OUT),
                    new KeyValue(tile.translateYProperty(), 0, EASE_OUT)));
        }

        List<Node> rows = scoreRows.getChildren();
        for (int i = 0; i < rows.size(); i++) {
            Node row = rows.get(i);
            double rowOpacity = row.getOpacity();
            restEntranceOpacity.put(row, rowOpacity);
            row.setOpacity(0);
            row.setTranslateX(-8);
            double start = delayMs + 65 + i * 26;
            frames.add(new KeyFrame(Duration.millis(start),
                    new KeyValue(row.opacityProperty(), 0),
                    new KeyValue(row.translateXProperty(), -8)));
            frames.add(new KeyFrame(Duration.millis(start + 140),
                    new KeyValue(row.opacityProperty(), rowOpacity, EASE_OUT),
                    new KeyValue(row.translateXProperty(), 0, EASE_OUT)));
        }

        entranceAnimation = new Timeline(frames.toArray(new KeyFrame[0]));
        entranceAnimation.setOnFinished(event -> {
            entranceAnimation = null;
            resetEntranceNodes();
            for (Runnable sync : tileMotionSyncs) {
                sync.run();
            }
        });
        entranceAnimation.play();
    }

    public void stopEntrance() {
        if (entranceAnimation == null) {
            return;
        }
        entranceAnimation.stop();
        entranceAnimation = null;
        resetEntranceNodes();
    }

    private void resetEntranceNodes() {
        scoresCardWrap.setOpacity(restEntranceOpacity.getOrDefault(scoresCardWrap, scoresCardWrap.getOpacity()));
        scoresCardWrap.setTranslateY(0);
        scoresHighlight.setClip(null);
        for (Node tile : entranceTiles) {
            tile.setOpacity(restEntranceOpacity.getOrDefault(tile, tile.getOpacity()));
            tile.setTranslateY(0);
        }
        for (Node row : scoreRows.getChildren()) {
            row.setOpacity(restEntranceOpacity.getOrDefault(row, row.getOpacity()));
            row.setTranslateX(0);
        }
    }

    private void buildScoresCard() {
        Pane cardWrap = new Pane();
        scoresCardWrap = cardWrap;
        cardWrap.setId("scores-card-wrap");
        place(this, cardWrap, 46, 54, CARD_WIDTH, CARD_HEIGHT);
        cardWrap.setRotate(-1.2);

        Region paper = new Region();
        paper.setId("scores-card");
        paper.getStyleClass().add("coupon");
        place(cardWrap, paper, 0, 0, CARD_WIDTH, CARD_HEIGHT);

        VBox content = new VBox();
        content.setPadding(new Insets(26, 24, 22, 24));
        place(cardWrap, content, 0, 0, CARD_WIDTH, CARD_HEIGHT);

        StackPane headingBox = new StackPane();
        headingBox.setAlignment(Pos.BOTTOM_LEFT);
        Rectangle highlight = new Rectangle(216, 14);
        scoresHighlight = highlight;
        highlight.getStyleClass().add("scores-highlight");
        highlight.setTranslateX(-6);
        highlight.setTranslateY(-2);
        highlight.setRotate(-0.8);
        highlight.setMouseTransparent(true);

        Label title = new Label("TOP 5 SCORES");
        title.setId("scores-title");
        title.getStyleClass().add("scores-title");
        headingBox.getChildren().addAll(highlight, title);
        VBox.setMargin(headingBox, new Insets(0, 0, 18, 0));

        HBox columns = new HBox(8);
        columns.getStyleClass().add("scores-cols");
        columns.setAlignment(Pos.CENTER_LEFT);
        columns.getChildren().addAll(
                colLabel("#", 24, Pos.CENTER_LEFT),
                colLabel("PLAYER", 94, Pos.CENTER_LEFT),
                colLabel("GAME", 102, Pos.CENTER_LEFT),
                colLabel("SCORE", 56, Pos.CENTER_RIGHT));
        VBox.setMargin(columns, new Insets(0, 0, 6, 0));

        scoreRows.setId("scores-list");
        VBox.setVgrow(scoreRows, Priority.ALWAYS);

        StackPane body = new StackPane(scoreRows, scoresStamp);
        VBox.setVgrow(body, Priority.ALWAYS);

        content.getChildren().addAll(headingBox, columns, body);

        Polygon tapeTop = tapeStrip("menu-tape-1");
        tapeTop.relocate(-22, -8);
        tapeTop.setRotate(-34);
        Polygon tapeBottom = tapeStrip("menu-tape-2");
        tapeBottom.relocate(CARD_WIDTH - 56, CARD_HEIGHT - 16);
        tapeBottom.setRotate(-34);
        cardWrap.getChildren().addAll(tapeTop, tapeBottom);
    }

    private void buildTilesGrid() {
        Pane grid = new Pane();
        grid.setId("game-tiles-grid");
        place(this, grid, 430, 54, TILE_WIDTH * 2 + TILE_GAP, TILE_HEIGHT * 2 + TILE_GAP);

        addTile(grid, BLACKJACK_ID, "BLACKJACK", "tile-blackjack", blackjackIcon(), 0, 0, -1.3);
        addTile(grid, SNAKE_ID, "SNAKE", "tile-snake", snakeIcon(), TILE_WIDTH + TILE_GAP, 0, 1.1);
        addTile(grid, CONNECT_FOUR_ID, "CONNECT FOUR", "tile-connect-four", connectFourIcon(),
                0, TILE_HEIGHT + TILE_GAP, 0.9);

        Region emptySlot = new Region();
        emptySlot.setId("tile-empty");
        emptySlot.getStyleClass().add("tile-empty");
        emptySlot.setFocusTraversable(false);
        emptySlot.setMouseTransparent(true);
        emptySlot.setRotate(-0.8);
        place(grid, emptySlot, TILE_WIDTH + TILE_GAP, TILE_HEIGHT + TILE_GAP, TILE_WIDTH, TILE_HEIGHT);
        entranceTiles.add(emptySlot);
    }

    private void addTile(Pane grid, String gameId, String labelText, String colorClass,
                         Node icon, double x, double y, double baseAngle) {
        Button button = new Button();
        button.setId("tile-" + gameId);
        button.getStyleClass().addAll("game-tile", colorClass);
        button.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
        button.setPadding(Insets.EMPTY);
        button.setPickOnBounds(true);
        button.setRotate(baseAngle);

        DropShadow shadow = Zine.hardShadow(6, 6, Zine.INK);
        button.setEffect(shadow);

        Label name = new Label(labelText);
        name.getStyleClass().add("tile-name");

        VBox face = new VBox(14, icon, name);
        face.setAlignment(Pos.CENTER);
        face.setPadding(new Insets(14, 12, 14, 12));

        CompactStamp stamp = new CompactStamp("stamp-" + gameId, "NOT READY", true);
        StackPane graphic = new StackPane(face, stamp);
        fix(graphic, TILE_WIDTH - 5, TILE_HEIGHT - 5);
        button.setGraphic(graphic);

        wireTileMotion(button, shadow, baseAngle);
        button.setOnAction(event -> onGameSelected.accept(gameId));

        place(grid, button, x, y, TILE_WIDTH, TILE_HEIGHT);
        gameButtons.put(gameId, button);
        tileStamps.put(gameId, stamp);
        entranceTiles.add(button);
    }

    private void wireTileMotion(Button button, DropShadow shadow, double baseAngle) {
        Timeline[] motion = new Timeline[1];
        Runnable sync = () -> {
            if (entranceAnimation != null) {
                if (!button.isPressed()) {
                    return;
                }
                stopEntrance();
            }
            if (motion[0] != null) {
                motion[0].stop();
                motion[0] = null;
            }
            if (button.isPressed()) {
                button.setRotate(0);
                button.setTranslateX(3);
                button.setTranslateY(3);
                shadow.setOffsetX(2);
                shadow.setOffsetY(2);
                return;
            }
            boolean hovered = button.isHover();
            double targetAngle = hovered ? 0 : baseAngle;
            double targetY = hovered ? -3 : 0;
            double targetShadow = hovered ? 8 : 6;
            motion[0] = new Timeline(new KeyFrame(Duration.millis(120),
                    new KeyValue(button.rotateProperty(), targetAngle, EASE_OUT),
                    new KeyValue(button.translateXProperty(), 0, EASE_OUT),
                    new KeyValue(button.translateYProperty(), targetY, EASE_OUT),
                    new KeyValue(shadow.offsetXProperty(), targetShadow, EASE_OUT),
                    new KeyValue(shadow.offsetYProperty(), targetShadow, EASE_OUT)));
            motion[0].play();
        };
        tileMotionSyncs.add(sync);
        button.hoverProperty().addListener((observable, oldVal, newVal) -> sync.run());
        button.pressedProperty().addListener((observable, oldVal, newVal) -> sync.run());
    }

    private static HBox filledRow(int rank, ScoreRow entry, boolean last) {
        HBox row = new HBox(8);
        row.setId("score-row-" + rank);
        row.getStyleClass().add("score-row");
        if (last) {
            row.getStyleClass().add("score-row-last");
        }
        row.setAlignment(Pos.CENTER_LEFT);
        VBox.setVgrow(row, Priority.ALWAYS);

        Label rankLabel = sizedLabel(String.valueOf(rank), "score-rank", 24, Pos.CENTER_LEFT);
        Label playerLabel = sizedLabel(entry.player(), "score-player", 94, Pos.CENTER_LEFT);
        playerLabel.setTextOverrun(OverrunStyle.ELLIPSIS);
        Label gameLabel = sizedLabel(entry.gameTitle(), "score-game", 102, Pos.CENTER_LEFT);
        gameLabel.setTextOverrun(OverrunStyle.ELLIPSIS);
        Label scoreLabel = sizedLabel(String.valueOf(entry.score()), "score-pts", 56, Pos.CENTER_RIGHT);

        row.getChildren().addAll(rankLabel, playerLabel, gameLabel, scoreLabel);
        return row;
    }

    private static HBox emptyRow(int rank) {
        HBox row = new HBox(8);
        row.setId("score-row-" + rank);
        row.getStyleClass().addAll("score-row", "score-row-empty");
        row.setAlignment(Pos.CENTER_LEFT);
        VBox.setVgrow(row, Priority.ALWAYS);

        Label rankLabel = sizedLabel(String.valueOf(rank), "score-rank", 24, Pos.CENTER_LEFT);

        Line dots = new Line(0, 0, 268, 0);
        dots.setStroke(Zine.INK);
        dots.setOpacity(0.38);
        dots.setStrokeWidth(2);
        dots.getStrokeDashArray().setAll(2.0, 5.0);

        row.getChildren().addAll(rankLabel, dots);
        return row;
    }

    private static Label colLabel(String text, double width, Pos alignment) {
        return sizedLabel(text, "scores-col-label", width, alignment);
    }

    private static Label sizedLabel(String text, String styleClass, double width, Pos alignment) {
        Label label = new Label(text);
        label.getStyleClass().add(styleClass);
        label.setMinWidth(width);
        label.setPrefWidth(width);
        label.setMaxWidth(width);
        label.setAlignment(alignment);
        return label;
    }

    private static Polygon tapeStrip(String id) {
        Polygon tape = new Polygon(
                0, 2.4, 3, 0, 75, 0, 78, 2.8,
                75.5, 6.7, 78, 10.8, 75.5, 15.6, 78, 20.1,
                75, 24, 3, 24, 0, 20.4, 2.4, 15.6,
                0, 10.8, 2.4, 6.2);
        tape.setId(id);
        tape.getStyleClass().addAll("tape", "tape-strip");
        tape.setManaged(false);
        tape.setMouseTransparent(true);
        return tape;
    }

    private static Group blackjackIcon() {
        Rectangle back = new Rectangle(6, 10, 28, 36);
        back.setFill(Color.WHITE);
        back.setStroke(Zine.INK);
        back.setStrokeWidth(2.5);
        back.setRotate(-8);

        Rectangle front = new Rectangle(20, 6, 28, 36);
        front.setFill(Color.WHITE);
        front.setStroke(Zine.INK);
        front.setStrokeWidth(2.5);
        front.setRotate(6);

        Polygon diamond = new Polygon(34, 15, 39, 22, 34, 29, 29, 22);
        diamond.setFill(Zine.INK);

        Group group = new Group(back, front, diamond);
        group.setMouseTransparent(true);
        return group;
    }

    private static Group snakeIcon() {
        Group group = new Group();
        double[][] body = {{6, 32}, {18, 32}, {18, 20}, {30, 20}, {30, 8}};
        for (double[] cell : body) {
            Rectangle segment = new Rectangle(cell[0], cell[1], 12, 12);
            segment.setFill(Zine.INK);
            group.getChildren().add(segment);
        }
        Rectangle eye = new Rectangle(38, 11, 3, 3);
        eye.setFill(Color.WHITE);

        Rectangle food = new Rectangle(50, 22, 10, 10);
        food.setFill(Color.WHITE);
        food.setStroke(Zine.INK);
        food.setStrokeWidth(2.5);

        group.getChildren().addAll(eye, food);
        group.setMouseTransparent(true);
        return group;
    }

    private static Group connectFourIcon() {
        Rectangle frame = new Rectangle(4, 6, 52, 40);
        frame.setFill(Color.WHITE);
        frame.setStroke(Zine.INK);
        frame.setStrokeWidth(2.5);

        Group group = new Group(frame);
        double[] xs = {15, 30, 45};
        double[] ys = {16, 28, 39};
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                Circle disc = new Circle(xs[c], ys[r], 4.5);
                if ((r == 0 && c == 2) || (r == 1 && c == 1) || (r == 2 && c == 0)) {
                    disc.setFill(Zine.INK);
                } else if (r == 2 && c > 0) {
                    disc.setFill(Zine.PINK);
                    disc.setStroke(Zine.INK);
                    disc.setStrokeWidth(2);
                } else {
                    disc.setFill(Color.TRANSPARENT);
                    disc.setStroke(Zine.INK);
                    disc.setStrokeWidth(2);
                }
                group.getChildren().add(disc);
            }
        }
        group.setMouseTransparent(true);
        return group;
    }

    private static void fix(Region node, double w, double h) {
        node.setMinSize(w, h);
        node.setPrefSize(w, h);
        node.setMaxSize(w, h);
    }

    private static void place(Pane parent, Region node, double x, double y, double w, double h) {
        fix(node, w, h);
        node.resizeRelocate(x, y, w, h);
        parent.getChildren().add(node);
    }

    private static final class CompactStamp extends VBox {
        private static final double FULL_INK = 0.92;

        private final Label reason = new Label();
        private Animation animation;

        private CompactStamp(String id, String heading, boolean opaqueBacking) {
            setId(id);
            getStyleClass().add("stamp-compact");
            if (opaqueBacking) {
                getStyleClass().add("stamp-tile");
            }
            setVisible(false);
            setOpacity(FULL_INK);
            setMouseTransparent(true);
            setRotate(-12);
            setBlendMode(opaqueBacking ? BlendMode.SRC_OVER : BlendMode.MULTIPLY);
            setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);

            HBox word = new HBox(2);
            word.getStyleClass().add("stamp-compact-word");
            for (char letter : heading.toCharArray()) {
                word.getChildren().add(new Text(String.valueOf(letter)));
            }

            reason.setId(id + "-reason");
            reason.getStyleClass().add("stamp-compact-reason");
            reason.setWrapText(true);
            getChildren().addAll(word, reason);
        }

        private void slam(String message, boolean autoFade) {
            stopAnimation();
            reason.setText(message);
            setScaleX(1.38);
            setScaleY(1.38);
            setOpacity(0);
            setVisible(true);

            Timeline slam = new Timeline(
                    new KeyFrame(Duration.millis(110),
                            new KeyValue(scaleXProperty(), 0.96, EASE_IN),
                            new KeyValue(scaleYProperty(), 0.96, EASE_IN),
                            new KeyValue(opacityProperty(), 0.45, Interpolator.LINEAR)),
                    new KeyFrame(Duration.millis(200),
                            new KeyValue(scaleXProperty(), 1.0, EASE_OUT),
                            new KeyValue(scaleYProperty(), 1.0, EASE_OUT),
                            new KeyValue(opacityProperty(), FULL_INK, EASE_OUT)));
            if (!autoFade) {
                animation = slam;
                animation.setOnFinished(event -> animation = null);
                animation.play();
                return;
            }
            PauseTransition hold = new PauseTransition(Duration.millis(1400));
            FadeTransition fade = new FadeTransition(Duration.millis(150), this);
            fade.setFromValue(FULL_INK);
            fade.setToValue(0);
            fade.setInterpolator(EASE_OUT);
            SequentialTransition sequence = new SequentialTransition(slam, hold, fade);
            sequence.setOnFinished(event -> {
                animation = null;
                hide();
            });
            animation = sequence;
            animation.play();
        }

        private void hide() {
            stopAnimation();
            setVisible(false);
            setScaleX(1.0);
            setScaleY(1.0);
            setOpacity(FULL_INK);
        }

        private void stopAnimation() {
            if (animation != null) {
                animation.stop();
                animation = null;
            }
        }
    }
}
