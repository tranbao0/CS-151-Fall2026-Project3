package cs151.manager.games;

import cs151.manager.menu.MainMenuView;
import cs151.snake.SnakeView;
import javafx.scene.Parent;

public final class SnakeGameAdapter implements Game {
    private SnakeView activeView;

    @Override
    public String id() {
        return MainMenuView.SNAKE_ID;
    }

    @Override
    public String title() {
        return "Snake";
    }

    @Override
    public Parent start(GameSession session) {
        stop();
        SnakeView view = new SnakeView();
        view.setOnGameOver(session::reportScore);
        activeView = view;
        return view;
    }

    @Override
    public void stop() {
        if (activeView != null) {
            activeView.setOnGameOver(null);
            activeView.stop();
            activeView = null;
        }
    }
}
