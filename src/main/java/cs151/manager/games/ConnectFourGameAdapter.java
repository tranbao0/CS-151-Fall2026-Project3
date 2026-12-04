package cs151.manager.games;

import cs151.connectFour.ConnectFourGame;
import cs151.manager.menu.MainMenuView;
import javafx.scene.Parent;
import javafx.scene.input.KeyCode;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

public final class ConnectFourGameAdapter implements Game {
    private ConnectFourGame activeGame;
    private VBox activeView;

    @Override
    public String id() {
        return MainMenuView.CONNECT_FOUR_ID;
    }

    @Override
    public String title() {
        return "Connect 4";
    }

    @Override
    public Parent start(GameSession session) {
        stop();
        ConnectFourGame game = new ConnectFourGame();
        game.setOnGameOver(session::reportScore);
        game.setOnExit(session::exitGame);

        GridPane grid = game.getGrid();
        grid.setPrefWidth(Region.USE_COMPUTED_SIZE);
        grid.setMaxWidth(Region.USE_PREF_SIZE);

        VBox view = game.getEntireView();
        view.setFocusTraversable(true);
        view.setOnKeyPressed(event -> {
            game.handleKey(event);
            KeyCode code = event.getCode();
            if (code == KeyCode.LEFT || code == KeyCode.RIGHT || code == KeyCode.ENTER) {
                event.consume();
            }
        });
        view.addEventFilter(MouseEvent.MOUSE_PRESSED, event -> view.requestFocus());

        activeGame = game;
        activeView = view;
        return view;
    }

    @Override
    public void stop() {
        if (activeView != null) {
            activeView.setOnKeyPressed(null);
            activeView = null;
        }
        if (activeGame != null) {
            activeGame.setOnGameOver(null);
            activeGame.setOnExit(null);
            activeGame = null;
        }
    }
}
