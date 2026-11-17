package cs151.ui;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertEquals;

import javafx.scene.image.PixelReader;
import javafx.scene.paint.Color;
import javafx.scene.paint.ImagePattern;

import org.junit.jupiter.api.Test;

class ZineTest {
    @Test
    void gridDrawsMajorAndMinorLinesOnATransparentTile() {
        Color minor = Color.BLUE;
        Color major = Color.RED;
        ImagePattern pattern = Zine.grid(minor, major, 20, 5);
        PixelReader pixels = pattern.getImage().getPixelReader();
        assertEquals(100, pattern.getImage().getWidth());
        assertEquals(100, pattern.getImage().getHeight());
        assertEquals(major, pixels.getColor(0, 37));
        assertEquals(major, pixels.getColor(37, 0));
        assertEquals(minor, pixels.getColor(40, 37));
        assertEquals(minor, pixels.getColor(37, 60));
        assertEquals(Color.TRANSPARENT, pixels.getColor(37, 37));
    }

    @Test
    void bundledFontsAndLicensesExist() {
        for (String file : new String[] {
                "ArchivoBlack-Regular.ttf", "IBMPlexMono-Regular.ttf", "IBMPlexMono-Bold.ttf",
                "ArchivoBlack-OFL.txt", "IBMPlexMono-OFL.txt"}) {
            assertNotNull(getClass().getResource("/cs151/ui/fonts/" + file), file);
        }
    }
}
