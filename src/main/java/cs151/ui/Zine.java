package cs151.ui;

import java.io.IOException;
import java.io.InputStream;

import javafx.scene.effect.BlurType;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.PixelWriter;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;
import javafx.scene.paint.ImagePattern;
import javafx.scene.text.Font;

public final class Zine {
    public static final double PAGE_WIDTH = 960;
    public static final double PAGE_HEIGHT = 600;
    public static final double WINDOW_HEIGHT = 670;
    public static final Color PAPER = Color.web("#ffffff");
    public static final Color SHEET = Color.web("#ffffff");
    public static final Color INK = Color.web("#1d1d1d");
    public static final Color PINK = Color.web("#ff4f8b");
    public static final Color YELLOW = Color.web("#ffd23f");
    public static final Color BLUE = Color.web("#7aa7ff");
    public static final Color RISO_BLUE = Color.web("#2b59ff");
    public static final String HEADING = "Archivo Black";
    public static final String BODY = "IBM Plex Mono";
    private static boolean fontsLoaded;

    private Zine() {
    }

    public static synchronized void loadFonts() {
        if (fontsLoaded) {
            return;
        }
        for (String file : new String[] {
                "ArchivoBlack-Regular.ttf", "IBMPlexMono-Regular.ttf", "IBMPlexMono-Bold.ttf"}) {
            try (InputStream stream = Zine.class.getResourceAsStream("/cs151/ui/fonts/" + file)) {
                if (stream == null || Font.loadFont(stream, 12) == null) {
                    throw new IllegalStateException("Cannot load font: " + file);
                }
            } catch (IOException ex) {
                throw new IllegalStateException("Cannot load font: " + file, ex);
            }
        }
        fontsLoaded = true;
    }

    // Graph paper tile with 1px lines: cell is the line spacing in pixels, and every is the number of cells between major lines.
    public static ImagePattern grid(Color minor, Color major, int cell, int every) {
        int size = cell * every;
        WritableImage tile = new WritableImage(size, size);
        PixelWriter pixels = tile.getPixelWriter();
        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                if (x == 0 || y == 0) {
                    pixels.setColor(x, y, major);
                } else if (x % cell == 0 || y % cell == 0) {
                    pixels.setColor(x, y, minor);
                }
            }
        }
        return new ImagePattern(tile, 0, 0, size, size, false);
    }

    public static DropShadow hardShadow(double dx, double dy, Color color) {
        return new DropShadow(BlurType.ONE_PASS_BOX, color, 0, 1, dx, dy);
    }

    public static String stylesheet() {
        return Zine.class.getResource("/cs151/ui/zine.css").toExternalForm();
    }
}
