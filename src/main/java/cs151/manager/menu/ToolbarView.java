package cs151.manager.menu;

import cs151.ui.Zine;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;
import javafx.scene.shape.Arc;
import javafx.scene.shape.ArcType;
import javafx.scene.shape.Line;
import javafx.scene.shape.Polygon;

public final class ToolbarView extends HBox {
    public static final double HEIGHT = 58;

    private final Button menuButton = new Button("MAIN MENU");
    private final Label errorLabel = new Label();
    private final Label playerLabel = new Label();
    private final Button musicButton = new Button("MUSIC");
    private final Button logoutButton = new Button("LOG OUT");

    public ToolbarView() {
        setId("toolbar");
        getStyleClass().add("toolbar");
        setAlignment(Pos.CENTER_LEFT);
        setSpacing(14);
        setMinHeight(HEIGHT);
        setPrefHeight(HEIGHT);
        setMaxHeight(HEIGHT);

        menuButton.setId("toolbar-menu");
        menuButton.getStyleClass().add("toolbar-button");
        menuButton.setPickOnBounds(true);
        menuButton.setFocusTraversable(false);

        errorLabel.setId("toolbar-error");
        errorLabel.getStyleClass().add("toolbar-error");
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        playerLabel.setId("toolbar-player");
        playerLabel.getStyleClass().add("toolbar-player");

        musicButton.setId("toolbar-music");
        musicButton.getStyleClass().add("toolbar-button");
        musicButton.setGraphicTextGap(7);
        musicButton.setMinWidth(106);
        musicButton.setPickOnBounds(true);
        musicButton.setFocusTraversable(false);

        logoutButton.setId("toolbar-logout");
        logoutButton.getStyleClass().add("toolbar-button");
        logoutButton.setPickOnBounds(true);
        logoutButton.setFocusTraversable(false);

        getChildren().addAll(menuButton, errorLabel, spacer, playerLabel, musicButton, logoutButton);
        setOnMenu(true);
        setMuted(false);
    }

    public void setPlayerName(String name) {
        playerLabel.setText(name);
    }

    public void setOnMenu(boolean onMenu) {
        menuButton.setDisable(onMenu);
        if (onMenu) {
            if (!menuButton.getStyleClass().contains("toolbar-button-active")) {
                menuButton.getStyleClass().add("toolbar-button-active");
            }
        } else {
            menuButton.getStyleClass().remove("toolbar-button-active");
        }
    }

    public void setMuted(boolean muted) {
        musicButton.setText(muted ? "MUTED" : "MUSIC");
        musicButton.setGraphic(speakerIcon(muted));
        if (muted) {
            if (!musicButton.getStyleClass().contains("toolbar-button-muted")) {
                musicButton.getStyleClass().add("toolbar-button-muted");
            }
        } else {
            musicButton.getStyleClass().remove("toolbar-button-muted");
        }
    }

    public void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }

    public void clearError() {
        errorLabel.setText("");
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);
    }

    public Button getMenuButton() {
        return menuButton;
    }

    public Button getMusicButton() {
        return musicButton;
    }

    public Button getLogoutButton() {
        return logoutButton;
    }

    public Label getPlayerLabel() {
        return playerLabel;
    }

    public Label getErrorLabel() {
        return errorLabel;
    }

    private static Group speakerIcon(boolean muted) {
        Polygon cone = new Polygon(0, 5, 4, 5, 9, 1, 9, 13, 4, 9, 0, 9);
        cone.setFill(muted ? Color.web("#555555") : Zine.INK);

        Group icon = new Group(cone);
        if (muted) {
            Line slashA = new Line(11.5, 4, 16.5, 10);
            Line slashB = new Line(16.5, 4, 11.5, 10);
            for (Line slash : new Line[] {slashA, slashB}) {
                slash.setStroke(Color.web("#ff2f74"));
                slash.setStrokeWidth(2);
            }
            icon.getChildren().addAll(slashA, slashB);
        } else {
            Arc inner = new Arc(10, 7, 3.2, 3.8, -45, 90);
            Arc outer = new Arc(10, 7, 6.0, 6.4, -45, 90);
            for (Arc wave : new Arc[] {inner, outer}) {
                wave.setType(ArcType.OPEN);
                wave.setFill(Color.TRANSPARENT);
                wave.setStroke(Zine.INK);
                wave.setStrokeWidth(1.8);
            }
            icon.getChildren().addAll(inner, outer);
        }
        return icon;
    }
}
