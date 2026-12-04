package cs151.blackjack;

import java.util.function.IntConsumer;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/*
The Blackjack screen the game manager shows. It starts on the Blackjack menu
(New Game or Load Game) and switches to the table once a game begins.
Going back to the main menu is handled by the shared toolbar, not here.

To hear about the player's money after each round (for high scores):
    BlackjackView view = new BlackjackView();
    view.setOnRoundEnd(money -> ...);
*/
public final class BlackjackView extends StackPane {
    private IntConsumer onRoundEnd = money -> { };
    private BlackjackTable activeTable;

    public BlackjackView() {
        showMenu();
    }

    public void setOnRoundEnd(IntConsumer listener) {
        onRoundEnd = listener == null ? money -> { } : listener;
    }

    public void stop() {
        if (activeTable != null) {
            activeTable.stop();
            activeTable = null;
        }
    }

    private void showMenu() {
        stop();
        Label title = new Label("BLACKJACK");
        title.setStyle("-fx-font-family: 'Archivo Black'; -fx-font-size: 48px;");

        Button newGame = new Button("New Game");
        newGame.getStyleClass().add("login-button");
        newGame.setOnAction(event -> showTable(new BlackjackGame()));

        Label loadHint = new Label("Or paste a save string to continue a game:");
        TextArea saveBox = new TextArea();
        saveBox.setWrapText(true);
        saveBox.setPrefSize(440, 110);
        saveBox.setMaxWidth(440);
        Label error = new Label();
        error.setStyle("-fx-text-fill: #d62839;");

        Button load = new Button("Load Game");
        load.getStyleClass().add("login-button");
        load.setOnAction(event -> {
            try {
                showTable(SaveStateCodec.decode(saveBox.getText()));
            } catch (InvalidSaveException exception) {
                error.setText(exception.getMessage());
            }
        });

        VBox menu = new VBox(14, title, newGame, loadHint, saveBox, load, error);
        menu.setAlignment(Pos.CENTER);
        menu.setPadding(new Insets(20));
        getChildren().setAll(menu);
    }

    private void showTable(BlackjackGame game) {
        stop();
        activeTable = new BlackjackTable(game, this::showMenu, money -> onRoundEnd.accept(money));
        getChildren().setAll(activeTable);
    }
}
