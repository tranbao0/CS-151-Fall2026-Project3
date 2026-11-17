package cs151.manager.login;

import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.SVGPath;
import cs151.ui.Zine;

public final class LoginView extends Pane {
    private final TextField usernameField = new TextField();
    private final PasswordField passwordField = new PasswordField();
    private final Button loginButton = new Button("LET ME IN");
    private final Hyperlink createLink = new Hyperlink("new? make an account →");

    public LoginView() {
        fix(this, 960, 600);
        Pane title = new Pane();
        place(this, title, 64, 80, 340, 200);
        title.setRotate(-2);
        cutout("SOME", "title-some", "some", title, 0, 0).setRotate(-4);
        SVGPath circle = new SVGPath();
        circle.setId("title-circle");
        circle.getStyleClass().add("marker");
        circle.setContent("M30 10 C 90 -8, 196 4, 194 40 C 192 76, 60 86, 14 62 C -10 48, 8 16, 60 8");
        circle.setLayoutX(-16);
        circle.setLayoutY(-14);
        Label star = new Label("*");
        star.setId("title-star");
        star.getStyleClass().add("marker-star");
        star.setRotate(14);
        star.relocate(190, -20);
        title.getChildren().addAll(circle, star);
        cutout("CLASSIC", "title-classic", "classic", title, 0, 57);
        cutout("GAMES", "title-games", "games", title, 4, 114);
        label("we only built three lol", "tagline", "tagline", this, 68, 288, 340, 30);
        label("CS 151: Object-Oriented Design · Fall 2026", "course", "course", this, 64, 540, 440, 26);

        Pane coupon = new Pane();
        coupon.setId("coupon");
        coupon.getStyleClass().add("coupon");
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
        for (javafx.scene.shape.Shape part : new javafx.scene.shape.Shape[] {a, b, bladeA, bladeB}) {
            part.setStroke(Zine.INK);
            part.setStrokeWidth(2);
        }
        scissors.getChildren().addAll(a, b, bladeA, bladeB);
        return scissors;
    }

    private static Label cutout(String text, String id, String color, Pane parent, double x, double y) {
        Label label = new Label(text);
        label.setId(id);
        label.getStyleClass().addAll("cutout", color);
        label.setMinSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        label.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        label.relocate(x, y);
        parent.getChildren().add(label);
        return label;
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
