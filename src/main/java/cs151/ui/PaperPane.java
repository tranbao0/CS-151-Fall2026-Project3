package cs151.ui;

import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.paint.ImagePattern;

public final class PaperPane extends StackPane {
    private final ImagePattern grid = Zine.grid(Color.web("#9cc9ef"), Color.web("#4f9de0"), 20, 5);

    public PaperPane() {
        widthProperty().addListener(observable -> anchorGrid());
        heightProperty().addListener(observable -> anchorGrid());
        anchorGrid();
        getStyleClass().add("paper");
    }

    /*
    The grid lines up with the centered page, which StackPane snaps to whole pixels.
    The anchor sits one tile off-screen, since the software renderer can double the line at the anchor.
    */
    private void anchorGrid() {
        double x = offScreen(snapPositionX((getWidth() - Zine.PAGE_WIDTH) / 2), grid.getWidth());
        double y = offScreen(snapPositionY((getHeight() - Zine.PAGE_HEIGHT) / 2), grid.getHeight());
        ImagePattern anchored = new ImagePattern(grid.getImage(), x, y, grid.getWidth(), grid.getHeight(), false);
        setBackground(new Background(new BackgroundFill(Zine.PAPER, null, null),
                new BackgroundFill(anchored, null, null)));
    }

    private static double offScreen(double offset, double tile) {
        return offset - (Math.floor(offset / tile) + 1) * tile;
    }
}
