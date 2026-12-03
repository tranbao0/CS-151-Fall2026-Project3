package cs151;

import cs151.manager.accounts.AccountService;
import cs151.manager.accounts.FileAccountStore;
import cs151.manager.accounts.Username;
import cs151.manager.audio.MusicPlayer;
import cs151.manager.audio.MusicTrack;
import cs151.manager.games.Game;
import cs151.manager.login.LoginController;
import cs151.manager.login.LoginView;
import cs151.manager.menu.MainMenuView;
import cs151.manager.menu.MenuController;
import cs151.manager.menu.ToolbarView;
import cs151.manager.scores.FileHighScoreStore;
import cs151.manager.scores.HighScoreService;
import cs151.ui.PaperPane;
import cs151.ui.Zine;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import javafx.application.Application;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class GameManagerApp extends Application {
    private AccountService accounts;
    private MenuController menuController;
    private MusicPlayer musicPlayer;
    private Scene scene;
    private Username currentPlayer;

    @Override
    public void start(Stage stage) {
        Zine.loadFonts();
        accounts = new AccountService(new FileAccountStore(Path.of("user_accounts.txt")));
        HighScoreService scores = new HighScoreService(new FileHighScoreStore(Path.of("high_scores.txt")));
        menuController = new MenuController(scores, registeredGames());
        musicPlayer = new MusicPlayer();

        scene = new Scene(createLoginRoot(), Zine.PAGE_WIDTH, Zine.PAGE_HEIGHT);
        scene.getStylesheets().add(Zine.stylesheet());
        stage.setScene(scene);
        stage.setTitle("Some Classic Games");
        stage.setOnCloseRequest(event -> {
            menuController.stopActiveGame();
            musicPlayer.stop();
        });
        stage.show();
        // The window size includes the title bar and frame, so the minimum is read after show.
        stage.setMinWidth(stage.getWidth());
        stage.setMinHeight(stage.getHeight());
    }

    protected List<Game> registeredGames() {
        return List.of();
    }

    private Parent createLoginRoot() {
        PaperPane paper = new PaperPane();
        LoginView view = new LoginView();
        paper.getChildren().add(view);
        new LoginController(view, accounts, this::showMainMenu);
        return paper;
    }

    private void showMainMenu(Username player) {
        currentPlayer = player;
        menuController.stopActiveGame();
        musicPlayer.play(MusicTrack.MENU);

        ToolbarView toolbar = new ToolbarView();
        toolbar.setPlayerName(player.displayName());
        toolbar.setOnMenu(true);
        toolbar.setMuted(musicPlayer.isMuted());

        MainMenuView menu = new MainMenuView();
        loadScoresInto(menu);

        BorderPane shell = new BorderPane();
        shell.setTop(toolbar);
        StackPane content = new StackPane(menu);
        shell.setCenter(content);

        toolbar.getMenuButton().setOnAction(event -> {
            menuController.stopActiveGame();
            musicPlayer.play(MusicTrack.MENU);
            toolbar.clearError();
            toolbar.setOnMenu(true);
            loadScoresInto(menu);
            content.getChildren().setAll(menu);
            menu.requestFocus();
        });
        toolbar.getMusicButton().setOnAction(event -> toolbar.setMuted(musicPlayer.toggleMute()));
        toolbar.getLogoutButton().setOnAction(event -> {
            menuController.stopActiveGame();
            musicPlayer.stop();
            currentPlayer = null;
            scene.setRoot(createLoginRoot());
        });
        menu.setOnGameSelected(gameId -> {
            if (!menuController.hasGame(gameId)) {
                menu.showTileNotice(gameId, "game not added yet");
                return;
            }
            toolbar.clearError();
            Parent gameView = menuController.startGame(gameId, currentPlayer, toolbar::showError);
            musicPlayer.playForGame(gameId);
            toolbar.setOnMenu(false);
            content.getChildren().setAll(gameView);
            gameView.requestFocus();
        });

        PaperPane paper = new PaperPane();
        paper.getChildren().add(shell);
        scene.setRoot(paper);
    }

    private void loadScoresInto(MainMenuView menu) {
        try {
            menu.setScores(menuController.loadTopScores());
        } catch (IOException exception) {
            menu.showScoresError("can't read high scores");
        }
    }
}
