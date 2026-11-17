package cs151.ui;

import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;

public final class PaperPane extends StackPane {
    public PaperPane() {
        setBackground(new Background(
                new BackgroundFill(Zine.PAPER, null, null),
                new BackgroundFill(Zine.grid(Color.web("#9cc9ef"), Color.web("#4f9de0"), 20, 5), null, null)));
        getStyleClass().add("paper");
    }
}
