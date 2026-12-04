package cs151.manager.audio;

import cs151.manager.menu.MainMenuView;
import java.net.URL;

public enum MusicTrack {
    MENU("/cs151/audio/menu.mp3"),
    BLACKJACK("/cs151/audio/blackjack.mp3"),
    SNAKE("/cs151/audio/snake.mp3"),
    CONNECT_FOUR("/cs151/audio/connect-four.mp3");

    private final String resourcePath;

    MusicTrack(String resourcePath) {
        this.resourcePath = resourcePath;
    }

    public String resourcePath() {
        return resourcePath;
    }

    public URL resourceUrl() {
        return MusicTrack.class.getResource(resourcePath);
    }

    public static MusicTrack forGame(String gameId) {
        if (gameId == null) {
            return MENU;
        }
        return switch (gameId) {
            case MainMenuView.BLACKJACK_ID -> BLACKJACK;
            case MainMenuView.SNAKE_ID -> SNAKE;
            case MainMenuView.CONNECT_FOUR_ID -> CONNECT_FOUR;
            default -> MENU;
        };
    }
}
