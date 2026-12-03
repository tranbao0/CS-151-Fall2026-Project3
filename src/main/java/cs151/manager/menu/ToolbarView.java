package cs151.manager.menu;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;

public final class ToolbarView extends HBox {
    public static final double HEIGHT = 58;

    private final Button menuButton = new Button("MAIN MENU");
    private final Label errorLabel = new Label();
    private final Label playerLabel = new Label();
    private final Button logoutButton = new Button("LOG OUT");

    public ToolbarView() {
        setId("toolbar");
        getStyleClass().add("toolbar");
        setAlignment(Pos.CENTER_LEFT);
        setSpacing(16);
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

        logoutButton.setId("toolbar-logout");
        logoutButton.getStyleClass().add("toolbar-button");
        logoutButton.setPickOnBounds(true);
        logoutButton.setFocusTraversable(false);

        getChildren().addAll(menuButton, errorLabel, spacer, playerLabel, logoutButton);
        setOnMenu(true);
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

    public Button getLogoutButton() {
        return logoutButton;
    }

    public Label getPlayerLabel() {
        return playerLabel;
    }

    public Label getErrorLabel() {
        return errorLabel;
    }
}
