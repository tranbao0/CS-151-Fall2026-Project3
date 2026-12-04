package cs151.manager.games;

import cs151.blackjack.BlackjackView;
import cs151.manager.menu.MainMenuView;
import javafx.scene.Parent;

public final class BlackjackGameAdapter implements Game {
    private BlackjackView activeView;

    @Override
    public String id() {
        return MainMenuView.BLACKJACK_ID;
    }

    @Override
    public String title() {
        return "Blackjack";
    }

    @Override
    public Parent start(GameSession session) {
        stop();
        BlackjackView view = new BlackjackView();
        view.setOnRoundEnd(session::reportScore);
        activeView = view;
        return view;
    }

    @Override
    public void stop() {
        if (activeView != null) {
            activeView.setOnRoundEnd(null);
            activeView.stop();
            activeView = null;
        }
    }
}
