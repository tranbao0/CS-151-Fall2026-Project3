package cs151.manager.login;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.RotateTransition;
import javafx.animation.SequentialTransition;
import javafx.animation.Timeline;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.control.*;
import javafx.scene.effect.BlendMode;
import javafx.scene.effect.DropShadow;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.SVGPath;
import javafx.scene.shape.Shape;
import javafx.scene.text.Text;
import javafx.scene.text.TextBoundsType;
import javafx.scene.transform.Rotate;
import javafx.scene.transform.Scale;
import javafx.util.Duration;
import cs151.ui.Zine;

public final class LoginView extends Pane {
    private final TextField usernameField = new TextField();
    private final PasswordField passwordField = new PasswordField();
    private final Button loginButton = new Button("LET ME IN");
    private final Hyperlink createLink = new Hyperlink("new? make an account →");

    private final TextField newUsernameField = new TextField();
    private final PasswordField newPasswordField = new PasswordField();
    private final PasswordField confirmPasswordField = new PasswordField();
    private final Button signupButton = new Button("SIGN ME UP");
    private final Hyperlink backLink = new Hyperlink("← back to log in");
    private final Pane flip = new Pane();
    private final Pane front = new Pane();
    private final Pane back = new Pane();
    private final DenialStamp frontStamp = new DenialStamp("stamp-front", 210);
    private final DenialStamp backStamp = new DenialStamp("stamp-back", 223);
    private boolean targetBack;
    private boolean flipping;
    private final DoubleProperty foldAngle = new SimpleDoubleProperty();
    private final Polygon[] cardEnds = new Polygon[2];
    private final DropShadow[] shadows = new DropShadow[2];

    private static final double CIRCLE_STROKE_LENGTH = 500;
    private static final Interpolator FORM_EASE = Interpolator.SPLINE(0.33, 1, 0.68, 1);

    private final Pane tilt = new Pane();
    private final SVGPath circle = new SVGPath();
    private final Label star = new Label("*");
    private final Map<Label, Double> baselines = new LinkedHashMap<>();
    private final Map<Label, Polygon[]> highlights = new LinkedHashMap<>();
    private final Map<Label, Double> restLabelOpacity = new LinkedHashMap<>();
    private double restTiltOpacity = 1;
    private double restCircleOpacity = 1;
    private double restStarOpacity = 1;
    private Timeline entranceAnimation;

    public LoginView() {
        fix(this, Zine.PAGE_WIDTH, Zine.PAGE_HEIGHT);
        titleWord("SOME", "some", 160);
        circle.setId("title-circle");
        circle.getStyleClass().add("marker");
        circle.setContent("M30 10 C 90 -8, 196 4, 194 40 C 192 76, 60 86, 14 62 C -10 48, 8 16, 60 8");
        circle.setManaged(false);
        circle.setScaleX(64.0 / 44);
        circle.setScaleY(64.0 / 44);
        star.setId("title-star");
        star.getStyleClass().add("marker-star");
        star.setManaged(false);
        getChildren().addAll(circle, star);
        titleWord("CLASSIC", "classic", 240);
        titleWord("GAMES", "games", 320);
        baselineLabel("we only built three lol", "tagline", "tagline", 380);
        baselineLabel("CS 151: Object-Oriented Design · Fall 2026", "course", "course", 560);

        Pane coupon = new Pane();
        Region couponPaper = new Region();
        couponPaper.setId("coupon");
        couponPaper.getStyleClass().add("coupon");
        place(coupon, couponPaper, 0, 0, 416, 424);
        flip.setId("coupon-flip");
        flip.setRotationAxis(Rotate.Y_AXIS);
        tilt.setId("coupon-tilt");
        place(this, tilt, 474, 82, 416, 424);
        tilt.setRotate(1.5);
        place(tilt, flip, 0, 0, 416, 424);
        place(flip, coupon, 0, 0, 416, 424);
        front.setId("coupon-front");
        back.setId("coupon-back");
        place(coupon, front, 0, 0, 416, 424);
        place(coupon, back, 0, 0, 416, 424);
        back.setScaleX(-1);
        back.setVisible(false);
        label("USERNAME", "username-label", "form-label", front, 26, 93, 360, 24);
        usernameField.setId("username");
        usernameField.getStyleClass().add("form-line");
        place(front, usernameField, 26, 119, 364, 40);
        label("PASSWORD", "password-label", "form-label", front, 26, 181, 360, 24);
        passwordField.setId("password");
        passwordField.getStyleClass().add("form-line");
        place(front, passwordField, 26, 207, 364, 40);
        loginButton.setId("login-button");
        loginButton.getStyleClass().add("login-button");
        loginButton.setDefaultButton(true);
        // The pressed face moves inside fixed bounds, so a press near its edge stays on the button.
        loginButton.setPickOnBounds(true);
        place(front, loginButton, 26, 279, 183, 51);
        label("valid for one player only", "coupon-footer", "coupon-footer", front, 26, 379, 360, 25);

        // The header is added after the form so Tab goes username, password, button, then the link.
        Label heading = new Label("LOG IN");
        heading.setId("login-heading");
        heading.getStyleClass().add("login-heading");
        createLink.setId("create-link");
        createLink.getStyleClass().add("create-link");
        Region gap = new Region();
        HBox.setHgrow(gap, Priority.ALWAYS);
        HBox header = new HBox(heading, gap, createLink);
        header.setAlignment(Pos.BASELINE_LEFT);
        place(front, header, 26, 26, 364, 40);
        label("USERNAME", "new-username-label", "form-label", back, 26, 80, 360, 24);
        Label hint = label("3-16 letters, numbers, _ - .", "username-hint", "form-hint",
                back, 26, 80, 364, 24);
        hint.setAlignment(Pos.CENTER_RIGHT);
        newUsernameField.setId("new-username");
        newUsernameField.getStyleClass().add("form-line");
        place(back, newUsernameField, 26, 102, 364, 40);
        label("PASSWORD", "new-password-label", "form-label", back, 26, 156, 360, 24);
        newPasswordField.setId("new-password");
        newPasswordField.getStyleClass().add("form-line");
        place(back, newPasswordField, 26, 178, 364, 40);
        label("CONFIRM PASSWORD", "confirm-password-label", "form-label", back, 26, 232, 360, 24);
        confirmPasswordField.setId("confirm-password");
        confirmPasswordField.getStyleClass().add("form-line");
        place(back, confirmPasswordField, 26, 254, 364, 40);
        signupButton.setId("signup-button");
        signupButton.getStyleClass().add("login-button");
        signupButton.setPickOnBounds(true);
        place(back, signupButton, 26, 318, 183, 51);
        Label backHeading = new Label("NEW PLAYER");
        backHeading.setId("back-heading");
        backHeading.getStyleClass().add("login-heading");
        backLink.setId("back-link");
        backLink.getStyleClass().add("create-link");
        Region backGap = new Region();
        HBox.setHgrow(backGap, Priority.ALWAYS);
        HBox backHeader = new HBox(backHeading, backGap, backLink);
        backHeader.setAlignment(Pos.BASELINE_LEFT);
        place(back, backHeader, 26, 26, 364, 40);
        // The rotate angle drives the turn; the counter-rotation and the scale draw it flat on every renderer.
        Rotate cancel = new Rotate(0, 208, 212, 0, Rotate.Y_AXIS);
        Scale flat = new Scale(1, 1, 208, 212);
        flip.getTransforms().addAll(cancel, flat);
        flip.rotateProperty().addListener((observable, oldAngle, angle) -> {
            cancel.setAngle(-angle.doubleValue());
            flat.setX(Math.cos(Math.toRadians(angle.doubleValue())));
        });
        flip.rotateProperty().addListener((observable, oldAngle, angle) -> {
            boolean rear = angle.doubleValue() >= 90;
            if (back.isVisible() != rear) {
                front.setVisible(!rear);
                back.setVisible(rear);
                (rear ? loginButton : signupButton).setDefaultButton(false);
                (rear ? signupButton : loginButton).setDefaultButton(true);
                (rear ? newUsernameField : usernameField).requestFocus();
            }
        });
        createLink.setOnAction(event -> turn(true));
        backLink.setOnAction(event -> turn(false));
        front.getChildren().add(scissors("scissors-front"));
        back.getChildren().add(scissors("scissors-back"));
        front.getChildren().add(frontStamp);
        back.getChildren().add(backStamp);
        for (TextField field : List.of(usernameField, passwordField, newUsernameField,
                newPasswordField, confirmPasswordField)) {
            field.textProperty().addListener((observable, oldText, newText) -> clearDenial());
        }
        Pane tapeLayer = new Pane();
        tapeLayer.setId("tape-layer");
        place(tilt, tapeLayer, 0, 0, 416, 424);
        // Unmanaged, so moving tape points does not lay out the whole screen again.
        tapeLayer.setManaged(false);
        tapeLayer.setMouseTransparent(true);
        for (int i = 0; i < 2; i++) {
            Group strip = new Group();
            strip.setId("tape-" + (i + 1));
            strip.getStyleClass().add("tape-strip");
            Polygon page = new Polygon();
            page.setId(strip.getId() + "-page");
            page.getStyleClass().add("tape");
            Polygon card = new Polygon();
            card.setId(strip.getId() + "-card");
            card.getStyleClass().add("tape");
            cardEnds[i] = card;
            shadows[i] = new DropShadow();
            tapePoints(page, i, false, 0);
            strip.getChildren().addAll(page, card);
            tapeLayer.getChildren().add(strip);
        }
        foldAngle.addListener((observable, oldAngle, angle) -> updateTape());
        // Keys are dropped until the card finishes turning, so no key reaches either side mid-turn.
        addEventFilter(KeyEvent.ANY, event -> {
            if (flipping) {
                event.consume();
            }
        });
        updateTape();
    }

    public void deny(String reason) {
        DenialStamp stamp = targetBack ? backStamp : frontStamp;
        DenialStamp other = targetBack ? frontStamp : backStamp;
        other.hide();
        stamp.slam(reason);
    }

    public void clearDenial() {
        frontStamp.fade();
        backStamp.fade();
    }

    public void playEntrance(double delayMs) {
        stopEntrance();
        applyCss();
        layout();

        restTiltOpacity = tilt.getOpacity();
        restCircleOpacity = circle.getOpacity();
        restStarOpacity = star.getOpacity();
        restLabelOpacity.clear();
        for (Label label : baselines.keySet()) {
            restLabelOpacity.put(label, label.getOpacity());
        }

        List<KeyFrame> frames = new ArrayList<>();

        tilt.setOpacity(0);
        tilt.setTranslateY(14);
        if (delayMs > 0) {
            frames.add(new KeyFrame(Duration.millis(delayMs),
                    new KeyValue(tilt.opacityProperty(), 0),
                    new KeyValue(tilt.translateYProperty(), 14)));
        }
        frames.add(new KeyFrame(Duration.millis(delayMs + 210),
                new KeyValue(tilt.opacityProperty(), restTiltOpacity, FORM_EASE),
                new KeyValue(tilt.translateYProperty(), 0, FORM_EASE)));

        int labelIndex = 0;
        for (Label label : baselines.keySet()) {
            double targetOpacity = restLabelOpacity.get(label);
            label.setOpacity(0);
            label.setTranslateY(10);
            double start = delayMs + labelIndex * 30;
            frames.add(new KeyFrame(Duration.millis(start),
                    new KeyValue(label.opacityProperty(), 0),
                    new KeyValue(label.translateYProperty(), 10)));
            frames.add(new KeyFrame(Duration.millis(start + 150),
                    new KeyValue(label.opacityProperty(), targetOpacity, FORM_EASE),
                    new KeyValue(label.translateYProperty(), 0, FORM_EASE)));
            labelIndex++;
        }

        int wordIndex = 0;
        for (Polygon[] passes : highlights.values()) {
            for (int p = 0; p < passes.length; p++) {
                Polygon pass = passes[p];
                var bounds = pass.getBoundsInLocal();
                double fullWidth = bounds.getWidth() + 8;
                Rectangle clip = new Rectangle(bounds.getMinX() - 4, bounds.getMinY() - 4,
                        0, bounds.getHeight() + 8);
                pass.setClip(clip);
                double start = delayMs + 115 + wordIndex * 105 + p * 48;
                frames.add(new KeyFrame(Duration.millis(start),
                        new KeyValue(clip.widthProperty(), 0)));
                frames.add(new KeyFrame(Duration.millis(start + 185),
                        new KeyValue(clip.widthProperty(), fullWidth, FORM_EASE)));
            }
            wordIndex++;
        }

        circle.getStrokeDashArray().setAll(CIRCLE_STROKE_LENGTH, CIRCLE_STROKE_LENGTH);
        circle.setStrokeDashOffset(CIRCLE_STROKE_LENGTH);
        circle.setOpacity(0);
        double circleStart = delayMs + 340;
        frames.add(new KeyFrame(Duration.millis(circleStart),
                new KeyValue(circle.opacityProperty(), 0),
                new KeyValue(circle.strokeDashOffsetProperty(), CIRCLE_STROKE_LENGTH)));
        frames.add(new KeyFrame(Duration.millis(circleStart + 16),
                new KeyValue(circle.opacityProperty(), restCircleOpacity)));
        frames.add(new KeyFrame(Duration.millis(circleStart + 320),
                new KeyValue(circle.strokeDashOffsetProperty(), 0, FORM_EASE)));

        star.setOpacity(0);
        star.setScaleX(0.25);
        star.setScaleY(0.25);
        double starStart = delayMs + 630;
        frames.add(new KeyFrame(Duration.millis(starStart),
                new KeyValue(star.opacityProperty(), 0),
                new KeyValue(star.scaleXProperty(), 0.25),
                new KeyValue(star.scaleYProperty(), 0.25)));
        frames.add(new KeyFrame(Duration.millis(starStart + 75),
                new KeyValue(star.opacityProperty(), restStarOpacity, FORM_EASE),
                new KeyValue(star.scaleXProperty(), 1.18, FORM_EASE),
                new KeyValue(star.scaleYProperty(), 1.18, FORM_EASE)));
        frames.add(new KeyFrame(Duration.millis(starStart + 140),
                new KeyValue(star.scaleXProperty(), 1.0, FORM_EASE),
                new KeyValue(star.scaleYProperty(), 1.0, FORM_EASE)));

        entranceAnimation = new Timeline(frames.toArray(new KeyFrame[0]));
        entranceAnimation.setOnFinished(event -> {
            entranceAnimation = null;
            resetEntrance();
        });
        entranceAnimation.play();
    }

    public void stopEntrance() {
        if (entranceAnimation == null) {
            return;
        }
        entranceAnimation.stop();
        entranceAnimation = null;
        resetEntrance();
    }

    private void resetEntrance() {
        tilt.setOpacity(restTiltOpacity);
        tilt.setTranslateY(0);
        for (Label label : baselines.keySet()) {
            label.setOpacity(restLabelOpacity.getOrDefault(label, label.getOpacity()));
            label.setTranslateY(0);
        }
        for (Polygon[] passes : highlights.values()) {
            for (Polygon pass : passes) {
                pass.setClip(null);
            }
        }
        circle.getStrokeDashArray().clear();
        circle.setStrokeDashOffset(0);
        circle.setOpacity(restCircleOpacity);
        star.setOpacity(restStarOpacity);
        star.setScaleX(1);
        star.setScaleY(1);
    }

    private static final class DenialStamp extends VBox {
        private static final double FULL_INK = 0.9;
        private static final Interpolator EASE_IN = Interpolator.SPLINE(0.32, 0, 0.67, 0);
        private static final Interpolator EASE_OUT = Interpolator.SPLINE(0.33, 1, 0.68, 1);

        private final HBox word = new HBox(3);
        private final Label reason = new Label();
        private Animation animation;

        private DenialStamp(String id, double centerY) {
            setId(id);
            getStyleClass().add("stamp");
            setVisible(false);
            setOpacity(FULL_INK);
            setMouseTransparent(true);
            setRotate(-12);
            setBlendMode(BlendMode.MULTIPLY);
            layoutXProperty().bind(widthProperty().multiply(-0.5).add(208));
            layoutYProperty().bind(heightProperty().multiply(-0.5).add(centerY));

            word.setId(id + "-word");
            word.getStyleClass().add("stamp-word");
            for (char letter : "DENIED".toCharArray()) {
                word.getChildren().add(new Text(String.valueOf(letter)));
            }

            reason.setId(id + "-reason");
            reason.getStyleClass().add("stamp-reason");
            reason.setWrapText(true);
            getChildren().addAll(word, reason);
        }

        private void slam(String message) {
            stopAnimation();
            reason.setText(message);
            setScaleX(1.45);
            setScaleY(1.45);
            setOpacity(0);
            setVisible(true);
            animation = new Timeline(
                    new KeyFrame(Duration.millis(110),
                            new KeyValue(scaleXProperty(), 0.96, EASE_IN),
                            new KeyValue(scaleYProperty(), 0.96, EASE_IN),
                            new KeyValue(opacityProperty(), 0.405, Interpolator.LINEAR)),
                    new KeyFrame(Duration.millis(112),
                            new KeyValue(opacityProperty(), 0.765, Interpolator.LINEAR)),
                    new KeyFrame(Duration.millis(200),
                            new KeyValue(scaleXProperty(), 1.0, EASE_OUT),
                            new KeyValue(scaleYProperty(), 1.0, EASE_OUT),
                            new KeyValue(opacityProperty(), FULL_INK, EASE_OUT)));
            animation.setOnFinished(event -> animation = null);
            animation.play();
        }

        private void fade() {
            if (!isVisible() || animation instanceof FadeTransition) {
                return;
            }
            stopAnimation();
            FadeTransition fade = new FadeTransition(Duration.millis(120), this);
            fade.setFromValue(getOpacity());
            fade.setToValue(0);
            fade.setInterpolator(EASE_OUT);
            fade.setOnFinished(event -> {
                animation = null;
                hide();
            });
            animation = fade;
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

        @Override
        protected double computePrefWidth(double height) {
            return snappedLeftInset() + word.prefWidth(-1) + snappedRightInset();
        }
    }

    private void turn(boolean showBack) {
        if (flipping || targetBack == showBack) {
            return;
        }
        stopEntrance();
        flipping = true;
        targetBack = showBack;
        clearDenial();
        flip.setMouseTransparent(true);
        RotateTransition turn = new RotateTransition(Duration.millis(400), flip);
        turn.setFromAngle(showBack ? 0 : 180);
        turn.setToAngle(showBack ? 180 : 0);
        turn.setInterpolator(Interpolator.SPLINE(0.2, 0, 0, 1));
        Interpolator peelCurve = Interpolator.SPLINE(0.65, 0, 0.35, 1);
        Timeline peel = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(foldAngle, 0)),
                new KeyFrame(Duration.millis(200), new KeyValue(foldAngle, 160, peelCurve)));
        Timeline press = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(foldAngle, 160)),
                new KeyFrame(Duration.millis(200), new KeyValue(foldAngle, 0, peelCurve)));
        SequentialTransition sequence = new SequentialTransition(peel, turn, press);
        sequence.setOnFinished(event -> {
            foldAngle.set(0);
            flip.setRotate(showBack ? 180 : 0);
            flip.setMouseTransparent(false);
            flipping = false;
        });
        sequence.play();
    }

    private static Pane scissors(String id) {
        Pane scissors = new Pane();
        scissors.setId(id);
        scissors.setMouseTransparent(true);
        fix(scissors, 38, 30);
        scissors.relocate(-12, -12);
        Circle a = new Circle(5, 8, 5);
        Circle b = new Circle(5, 22, 5);
        Line bladeA = new Line(9, 10, 34, 26);
        Line bladeB = new Line(9, 20, 34, 2);
        for (Circle ring : new Circle[] {a, b}) {
            ring.setFill(Color.TRANSPARENT);
        }
        for (Shape part : new Shape[] {a, b, bladeA, bladeB}) {
            part.setStroke(Zine.INK);
            part.setStrokeWidth(2);
        }
        scissors.getChildren().addAll(a, b, bladeA, bladeB);
        return scissors;
    }

    private void baselineLabel(String text, String id, String style, double baseline) {
        Label label = new Label(text);
        label.setId(id);
        label.getStyleClass().add(style);
        baselines.put(label, baseline);
        getChildren().add(label);
    }

    private void titleWord(String text, String name, double baseline) {
        Polygon[] passes = new Polygon[2];
        for (int i = 0; i < passes.length; i++) {
            passes[i] = new Polygon();
            passes[i].setId("hl-" + name + "-" + (i + 1));
            passes[i].getStyleClass().addAll("highlighter", name);
            passes[i].setManaged(false);
            passes[i].setMouseTransparent(true);
            getChildren().add(passes[i]);
        }
        baselineLabel(text, "title-" + name, "title-word", baseline);
        Label label = (Label) getChildren().get(getChildren().size() - 1);
        highlights.put(label, passes);
    }

    @Override
    protected void layoutChildren() {
        super.layoutChildren();
        for (var entry : baselines.entrySet()) {
            Label label = entry.getKey();
            label.autosize();
            double baseline = entry.getValue();
            label.relocate(60, baseline - label.getBaselineOffset());
            if (!highlights.containsKey(label)) {
                continue;
            }
            Text measure = new Text(label.getText());
            measure.setFont(label.getFont());
            measure.setBoundsType(TextBoundsType.VISUAL);
            double width = Math.max(measure.getBoundsInLocal().getWidth(), label.getWidth());
            Text cap = new Text("H");
            cap.setFont(label.getFont());
            cap.setBoundsType(TextBoundsType.VISUAL);
            double height = cap.getBoundsInLocal().getHeight();
            var passes = highlights.get(label);
            stroke(passes[0], 50, baseline - height - 4, width + 12, height / 2 + 8,
                    label.getText().hashCode());
            stroke(passes[1], 56, baseline - height / 2 - 6, width + 6, height / 2 + 12,
                    label.getText().hashCode() + 1);
            if (label.getId().equals("title-some")) {
                var bounds = circle.getBoundsInParent();
                circle.setTranslateX(circle.getTranslateX() + 60 + width / 2 - bounds.getCenterX());
                circle.setTranslateY(circle.getTranslateY() + baseline - height / 2 - bounds.getCenterY());
                star.autosize();
                bounds = circle.getBoundsInParent();
                star.relocate(bounds.getMaxX() + 2, bounds.getMinY() - 20);
            }
        }
    }

    private static void stroke(Polygon polygon, double x, double y,
                               double width, double height, long seed) {
        Random random = new Random(seed);
        polygon.getPoints().clear();
        for (int i = 0; i <= 8; i++) {
            polygon.getPoints().addAll(x + 6 + i * (width - 6) / 8,
                    y + random.nextDouble() * 2.4 - 1.2);
        }
        for (int i = 8; i >= 0; i--) {
            polygon.getPoints().addAll(x + i * (width - 6) / 8,
                    y + height + random.nextDouble() * 2.4 - 1.2);
        }
    }

    private void updateTape() {
        double radians = Math.toRadians(foldAngle.get());
        double lift = Math.sin(radians);
        for (int i = 0; i < cardEnds.length; i++) {
            Polygon card = cardEnds[i];
            tapePoints(card, i, true, radians);
            if (Math.cos(radians) < 0) {
                if (!card.getStyleClass().contains("under")) {
                    card.getStyleClass().add("under");
                }
            } else {
                card.getStyleClass().remove("under");
            }
            DropShadow shadow = shadows[i];
            shadow.setRadius(5 * lift);
            shadow.setOffsetX(4 * lift);
            shadow.setOffsetY(6 * lift);
            shadow.setColor(Color.rgb(29, 29, 29, 0.4 * lift));
            card.setEffect(foldAngle.get() == 0 ? null : shadow);
        }
    }

    private static void tapePoints(Polygon polygon, int corner, boolean card, double angle) {
        List<Double> points = new ArrayList<>(22);
        double far = card ? -26 : 53;
        // A half-pixel overlap seals the shared edge during rasterization.
        double hinge = card ? 0 : -0.5;
        tapePoint(points, corner, hinge, -14, angle);
        tapePoint(points, corner, far, -14, angle);
        for (int i = 1; i <= 8; i++) {
            double torn = far + (card ? 1 : -1) * (i % 2) * 3;
            tapePoint(points, corner, torn, -14 + i * 3.5, angle);
        }
        tapePoint(points, corner, hinge, 14, angle);
        polygon.getPoints().setAll(points);
    }

    private static void tapePoint(List<Double> points, int corner, double s, double t, double angle) {
        double hx = corner == 0 ? 416 : 0;
        double hy = corner == 0 ? 0 : 424;
        double length = Math.hypot(208, 212);
        double ux = (hx - 208) / length;
        double uy = (hy - 212) / length;
        double scale = 120 / (120 + s * Math.sin(angle));
        double along = s * Math.cos(angle) * scale;
        points.add(hx + ux * along - uy * t * scale);
        points.add(hy + uy * along + ux * t * scale);
    }

    private static Label label(String text, String id, String styles, Pane parent,
                               double x, double y, double w, double h) {
        Label label = new Label(text);
        label.setId(id);
        label.getStyleClass().add(styles);
        place(parent, label, x, y, w, h);
        return label;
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

    public TextField getUsernameField() { return usernameField; }
    public PasswordField getPasswordField() { return passwordField; }
    public Button getLoginButton() { return loginButton; }
    public TextField getNewUsernameField() { return newUsernameField; }
    public PasswordField getNewPasswordField() { return newPasswordField; }
    public PasswordField getConfirmPasswordField() { return confirmPasswordField; }
    public Button getSignupButton() { return signupButton; }
    public Hyperlink getBackLink() { return backLink; }
    public Hyperlink getCreateLink() { return createLink; }
}
