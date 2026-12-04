package cs151.manager.audio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class MusicPlayerTest {
    @Test
    void bundlesNonEmptyMp3ResourceForEveryTrack() throws IOException {
        for (MusicTrack track : MusicTrack.values()) {
            assertNotNull(track.resourceUrl(), "Missing resource for " + track);
            try (InputStream stream = MusicTrack.class.getResourceAsStream(track.resourcePath())) {
                assertNotNull(stream);
                assertTrue(stream.readAllBytes().length > 1000, "Empty track: " + track);
            }
        }
    }

    @Test
    void mapsEachGameIdToItsOwnTrack() {
        assertEquals(MusicTrack.BLACKJACK, MusicTrack.forGame("blackjack"));
        assertEquals(MusicTrack.SNAKE, MusicTrack.forGame("snake"));
        assertEquals(MusicTrack.CONNECT_FOUR, MusicTrack.forGame("connect-four"));
        assertEquals(MusicTrack.MENU, MusicTrack.forGame("unknown"));
        assertEquals(MusicTrack.MENU, MusicTrack.forGame(null));
    }

    @Test
    void switchesTracksWithoutRestartingSameTrack() {
        RecordingBackend backend = new RecordingBackend();
        MusicPlayer player = new MusicPlayer(backend);

        player.play(MusicTrack.MENU);
        player.play(MusicTrack.MENU);
        player.playForGame("snake");
        player.playForGame("blackjack");
        player.play(MusicTrack.MENU);

        assertEquals(4, backend.played.size());
        assertTrue(backend.played.get(0).toExternalForm().endsWith("/menu.mp3"));
        assertTrue(backend.played.get(1).toExternalForm().endsWith("/snake.mp3"));
        assertTrue(backend.played.get(2).toExternalForm().endsWith("/blackjack.mp3"));
        assertTrue(backend.played.get(3).toExternalForm().endsWith("/menu.mp3"));
        assertEquals(MusicTrack.MENU, player.getCurrentTrack());
    }

    @Test
    void togglesMuteAndStopsCleanly() {
        RecordingBackend backend = new RecordingBackend();
        MusicPlayer player = new MusicPlayer(backend);

        player.play(MusicTrack.MENU);
        assertFalse(player.isMuted());
        assertTrue(player.toggleMute());
        assertTrue(backend.muted);
        assertFalse(player.toggleMute());
        assertFalse(backend.muted);

        player.stop();
        assertNull(player.getCurrentTrack());
        assertEquals(1, backend.stops);
    }

    @Test
    void disablesAudioAfterLinkageErrorWithoutBlockingPlaybackCalls() {
        int[] playCalls = {0};
        int[] muteCalls = {0};
        int[] stopCalls = {0};
        MusicPlayer player = new MusicPlayer(new MusicPlayer.Backend() {
            @Override
            public void play(URL mediaUrl, double volume, boolean muted) {
                playCalls[0]++;
                throw new UnsatisfiedLinkError("blocked native media library");
            }

            @Override
            public void setMuted(boolean muted) {
                muteCalls[0]++;
            }

            @Override
            public void stop() {
                stopCalls[0]++;
            }
        });

        player.play(MusicTrack.MENU);
        player.playForGame("snake");
        assertTrue(player.toggleMute());
        player.stop();

        assertEquals(1, playCalls[0]);
        assertEquals(0, muteCalls[0]);
        assertEquals(0, stopCalls[0]);
        assertNull(player.getCurrentTrack());
    }

    private static final class RecordingBackend implements MusicPlayer.Backend {
        private final List<URL> played = new ArrayList<>();
        private boolean muted;
        private int stops;

        @Override
        public void play(URL mediaUrl, double volume, boolean muted) {
            played.add(mediaUrl);
            this.muted = muted;
        }

        @Override
        public void setMuted(boolean muted) {
            this.muted = muted;
        }

        @Override
        public void stop() {
            stops++;
        }
    }
}
