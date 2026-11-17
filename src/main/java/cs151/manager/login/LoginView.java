package cs151.manager.login;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Random;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.SVGPath;
import javafx.scene.shape.Shape;
import javafx.scene.text.Text;
import javafx.scene.text.TextBoundsType;
import cs151.ui.Zine;

public final class LoginView extends Pane {
    private final TextField usernameField = new TextField();
    private final PasswordField passwordField = new PasswordField();
    private final Button loginButton = new Button("LET ME IN");
    private final Hyperlink createLink = new Hyperlink("new? make an account →");

    private final SVGPath circle = new SVGPath();
    private final Label star = new Label("*");
    private final Map<Label, Double> baselines = new LinkedHashMap<>();
    private final Map<Label, Polygon[]> highlights = new LinkedHashMap<>();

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
        place(this, coupon, 486, 82, 416, 424);
        coupon.setRotate(1.5);
        label("USERNAME", "username-label", "form-label", coupon, 26, 93, 360, 24);
        usernameField.setId("username");
        usernameField.getStyleClass().add("form-line");
        place(coupon, usernameField, 26, 119, 364, 40);
        label("PASSWORD", "password-label", "form-label", coupon, 26, 181, 360, 24);
        passwordField.setId("password");
        passwordField.getStyleClass().add("form-line");
        place(coupon, passwordField, 26, 207, 364, 40);
        loginButton.setId("login-button");
        loginButton.getStyleClass().add("login-button");
        // The pressed face moves inside fixed bounds, so a press near its edge stays on the button.
        loginButton.setPickOnBounds(true);
        place(coupon, loginButton, 26, 279, 183, 51);
        label("valid for one player only", "coupon-footer", "coupon-footer", coupon, 26, 379, 360, 25);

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
        place(coupon, header, 26, 26, 364, 40);
        coupon.getChildren().add(scissors());
        coupon.getChildren().addAll(tape("tape-1", 400, 10), tape("tape-2", 8, 426));
    }

    private static Pane scissors() {
        Pane scissors = new Pane();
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

    // A 96x28 strip of masking tape with torn ends, centered on (centerX, centerY) and tilted 35 degrees.
    private static Polygon tape(String id, double centerX, double centerY) {
        double width = 96;
        double height = 28;
        double tooth = height / 8;
        Polygon tape = new Polygon(0, 0, width, 0);
        for (int i = 1; i <= 8; i++) {
            tape.getPoints().addAll(width - (i % 2) * 3, i * tooth);
        }
        tape.getPoints().addAll(0.0, height);
        for (int i = 7; i >= 1; i--) {
            tape.getPoints().addAll((i % 2) * 3.0, i * tooth);
        }
        tape.setId(id);
        tape.getStyleClass().add("tape");
        tape.setManaged(false);
        tape.setMouseTransparent(true);
        tape.relocate(centerX - width / 2, centerY - height / 2);
        tape.setRotate(35);
        return tape;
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
    public Hyperlink getCreateLink() { return createLink; }
}
