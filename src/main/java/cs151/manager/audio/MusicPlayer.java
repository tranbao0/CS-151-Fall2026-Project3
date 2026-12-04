package cs151.manager.audio;

import java.net.URL;
import java.util.Objects;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.util.Duration;

public final class MusicPlayer {
    private static final double PLAYBACK_VOLUME = 0.6;

    interface Backend {
        void play(URL mediaUrl, double volume, boolean muted);

        void setMuted(boolean muted);

        void stop();
    }

    private final Backend backend;
    private MusicTrack currentTrack;
    private boolean muted;
    private boolean backendUnavailable;

    public MusicPlayer() {
        this(new JavaFxBackend());
    }

    MusicPlayer(Backend backend) {
        this.backend = Objects.requireNonNull(backend);
    }

    public void play(MusicTrack track) {
        Objects.requireNonNull(track);
        if (track == currentTrack) {
            return;
        }
        URL url = track.resourceUrl();
        if (url == null) {
            return;
        }
        currentTrack = track;
        if (backendUnavailable) {
            return;
        }
        try {
            backend.play(url, PLAYBACK_VOLUME, muted);
        } catch (LinkageError ignored) {
            backendUnavailable = true;
        } catch (RuntimeException ignored) {
            // Skip playback when the local audio backend cannot play this track.
        }
    }

    public void playForGame(String gameId) {
        play(MusicTrack.forGame(gameId));
    }

    public boolean isMuted() {
        return muted;
    }

    public void setMuted(boolean muted) {
        this.muted = muted;
        if (backendUnavailable) {
            return;
        }
        try {
            backend.setMuted(muted);
        } catch (LinkageError ignored) {
            backendUnavailable = true;
        } catch (RuntimeException ignored) {
            // Ignore audio backend errors when updating mute state.
        }
    }

    public boolean toggleMute() {
        setMuted(!muted);
        return muted;
    }

    public MusicTrack getCurrentTrack() {
        return currentTrack;
    }

    public void stop() {
        currentTrack = null;
        if (backendUnavailable) {
            return;
        }
        try {
            backend.stop();
        } catch (LinkageError ignored) {
            backendUnavailable = true;
        } catch (RuntimeException ignored) {
            // Ignore audio backend errors when stopping playback.
        }
    }

    private static final class JavaFxBackend implements Backend {
        private static final Duration FADE_DURATION = Duration.millis(400);

        private MediaPlayer activePlayer;
        private Timeline activeFade;

        @Override
        public void play(URL mediaUrl, double volume, boolean muted) {
            fadeOutAndDispose(activePlayer);
            activePlayer = null;
            stopFade();
            try {
                Media media = new Media(mediaUrl.toExternalForm());
                MediaPlayer player = new MediaPlayer(media);
                player.setCycleCount(MediaPlayer.INDEFINITE);
                player.setMute(muted);
                player.setVolume(0.0);
                player.setOnError(() -> disposeQuietly(player));
                activePlayer = player;
                player.play();
                activeFade = new Timeline(new KeyFrame(FADE_DURATION,
                        new KeyValue(player.volumeProperty(), volume)));
                activeFade.play();
            } catch (LinkageError error) {
                activePlayer = null;
                throw error;
            } catch (RuntimeException ignored) {
                // Headless or codec-less environments skip playback without blocking the app.
                activePlayer = null;
            }
        }

        @Override
        public void setMuted(boolean muted) {
            if (activePlayer != null) {
                activePlayer.setMute(muted);
            }
        }

        @Override
        public void stop() {
            stopFade();
            disposeQuietly(activePlayer);
            activePlayer = null;
        }

        private void stopFade() {
            if (activeFade != null) {
                activeFade.stop();
                activeFade = null;
            }
        }

        private static void fadeOutAndDispose(MediaPlayer previous) {
            if (previous == null) {
                return;
            }
            try {
                Timeline fade = new Timeline(new KeyFrame(FADE_DURATION,
                        new KeyValue(previous.volumeProperty(), 0.0)));
                fade.setOnFinished(event -> disposeQuietly(previous));
                fade.play();
            } catch (RuntimeException | LinkageError ignored) {
                disposeQuietly(previous);
            }
        }

        private static void disposeQuietly(MediaPlayer player) {
            if (player == null) {
                return;
            }
            try {
                player.stop();
                player.dispose();
            } catch (RuntimeException | LinkageError ignored) {
                // Ignore disposal errors from unavailable audio backends.
            }
        }
    }
}
