package cs151;

import cs151.manager.accounts.AccountService;
import cs151.manager.accounts.FileAccountStore;
import cs151.manager.accounts.Username;
import cs151.manager.audio.MusicPlayer;
import cs151.manager.audio.MusicTrack;
import cs151.manager.games.BlackjackGameAdapter;
import cs151.manager.games.ConnectFourGameAdapter;
import cs151.manager.games.Game;
import cs151.manager.games.SnakeGameAdapter;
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
import javafx.animation.Animation;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.util.Duration;

public class GameManagerApp extends Application {
    private static final Interpolator EASE_IN = Interpolator.SPLINE(0.32, 0, 0.67, 0);
    private static final Interpolator EASE_OUT = Interpolator.SPLINE(0.33, 1, 0.68, 1);

    private AccountService accounts;
    private MenuController menuController;
    private MusicPlayer musicPlayer;
    private PaperPane root;
    private Username currentPlayer;
    private Animation rootTransition;
    private Runnable finishRootTransition;
    private Animation contentTransition;
    private Runnable finishContentTransition;

    @Override
    public void start(Stage stage) {
        Zine.loadFonts();
        accounts = new AccountService(new FileAccountStore(Path.of("user_accounts.txt")));
        HighScoreService scores = new HighScoreService(new FileHighScoreStore(Path.of("high_scores.txt")));
        menuController = new MenuController(scores, registeredGames());
        musicPlayer = new MusicPlayer();

        root = new PaperPane();
        LoginView initialLogin = createLoginView();
        root.getChildren().add(initialLogin);
        Scene scene = new Scene(root, Zine.PAGE_WIDTH, Zine.WINDOW_HEIGHT);
        scene.getStylesheets().add(Zine.stylesheet());
        stage.setScene(scene);
        stage.setTitle("Some Classic Games");
        stage.setOnCloseRequest(event -> {
            finishPendingContentTransition();
            finishPendingRootTransition();
            menuController.stopActiveGame();
            musicPlayer.stop();
        });
        stage.show();
        initialLogin.playEntrance(120);
        // The window size includes the title bar and frame, so the minimum is read after show.
        stage.setMinWidth(stage.getWidth());
        stage.setMinHeight(stage.getHeight());
    }

    protected List<Game> registeredGames() {
        return List.of(
                new BlackjackGameAdapter(),
                new SnakeGameAdapter(),
                new ConnectFourGameAdapter());
    }

    private LoginView createLoginView() {
        LoginView view = new LoginView();
        new LoginController(view, accounts, this::showMainMenu);
        return view;
    }

    private void showMainMenu(Username player) {
        finishPendingContentTransition();
        finishPendingRootTransition();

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

        Runnable returnToMenu = () -> {
            finishPendingContentTransition();
            if (content.getChildren().isEmpty() || content.getChildren().get(0) == menu) {
                return;
            }
            menuController.stopActiveGame();
            musicPlayer.play(MusicTrack.MENU);
            toolbar.clearError();
            toolbar.setOnMenu(true);
            loadScoresInto(menu);
            Node departing = content.getChildren().get(0);
            transitionToMenu(content, departing, menu);
            menu.requestFocus();
        };
        toolbar.getMenuButton().setOnAction(event -> returnToMenu.run());
        toolbar.getMusicButton().setOnAction(event -> toolbar.setMuted(musicPlayer.toggleMute()));
        toolbar.getLogoutButton().setOnAction(event -> {
            finishPendingContentTransition();
            finishPendingRootTransition();
            menu.stopEntrance();
            menuController.stopActiveGame();
            musicPlayer.stop();
            currentPlayer = null;
            transitionToLogin(shell, toolbar);
        });
        menu.setOnGameSelected(gameId -> {
            if (!menuController.hasGame(gameId)) {
                menu.showTileNotice(gameId, "game not added yet");
                return;
            }
            finishPendingContentTransition();
            menu.stopEntrance();
            toolbar.clearError();
            Parent gameView = menuController.startGame(gameId, currentPlayer, toolbar::showError, returnToMenu);
            musicPlayer.playForGame(gameId);
            toolbar.setOnMenu(false);
            transitionToGame(content, menu, gameView);
            gameView.requestFocus();
        });

        Node departing = root.getChildren().get(0);
        if (departing instanceof LoginView login) {
            login.stopEntrance();
        }
        departing.setMouseTransparent(true);
        toolbar.setTranslateY(-ToolbarView.HEIGHT);
        root.getChildren().add(shell);
        menu.playEntrance(65);

        Timeline swap = new Timeline(
                new KeyFrame(Duration.millis(110),
                        new KeyValue(departing.opacityProperty(), 0, EASE_IN),
                        new KeyValue(departing.translateYProperty(), -16, EASE_IN)),
                new KeyFrame(Duration.millis(40),
                        new KeyValue(toolbar.translateYProperty(), -ToolbarView.HEIGHT)),
                new KeyFrame(Duration.millis(220),
                        new KeyValue(toolbar.translateYProperty(), 0, EASE_OUT)));
        Runnable finish = () -> {
            root.getChildren().remove(departing);
            resetNode(departing);
            resetNode(shell);
            toolbar.setTranslateY(0);
        };
        startRootTransition(swap, finish);
    }

    private void transitionToGame(StackPane content, MainMenuView menu, Parent gameView) {
        menu.setMouseTransparent(true);
        gameView.setOpacity(0);
        gameView.setTranslateY(12);
        content.getChildren().add(gameView);

        Timeline swap = new Timeline(
                new KeyFrame(Duration.millis(105),
                        new KeyValue(menu.opacityProperty(), 0, EASE_IN),
                        new KeyValue(menu.translateYProperty(), -12, EASE_IN)),
                new KeyFrame(Duration.millis(55),
                        new KeyValue(gameView.opacityProperty(), 0),
                        new KeyValue(gameView.translateYProperty(), 12)),
                new KeyFrame(Duration.millis(210),
                        new KeyValue(gameView.opacityProperty(), 1, EASE_OUT),
                        new KeyValue(gameView.translateYProperty(), 0, EASE_OUT)));
        Runnable finish = () -> {
            content.getChildren().remove(menu);
            resetNode(gameView);
            resetNode(menu);
        };
        startContentTransition(swap, finish);
    }

    private void transitionToMenu(StackPane content, Node departing, MainMenuView menu) {
        departing.setMouseTransparent(true);
        content.getChildren().add(menu);
        menu.playEntrance(55);

        Timeline swap = new Timeline(
                new KeyFrame(Duration.millis(110),
                        new KeyValue(departing.opacityProperty(), 0, EASE_IN),
                        new KeyValue(departing.translateYProperty(), 10, EASE_IN)));
        Runnable finish = () -> {
            content.getChildren().remove(departing);
            resetNode(departing);
            resetNode(menu);
        };
        startContentTransition(swap, finish);
    }

    private void transitionToLogin(BorderPane shell, ToolbarView toolbar) {
        LoginView loginView = createLoginView();
        shell.setMouseTransparent(true);
        root.getChildren().add(loginView);
        loginView.playEntrance(65);

        Timeline swap = new Timeline(
                new KeyFrame(Duration.millis(115),
                        new KeyValue(shell.opacityProperty(), 0, EASE_IN),
                        new KeyValue(toolbar.translateYProperty(), -ToolbarView.HEIGHT, EASE_IN)));
        Runnable finish = () -> {
            root.getChildren().remove(shell);
            resetNode(shell);
            toolbar.setTranslateY(0);
            resetNode(loginView);
        };
        startRootTransition(swap, finish);
    }

    private static void resetNode(Node node) {
        node.setMouseTransparent(false);
        node.setOpacity(1);
        node.setTranslateY(0);
    }

    private void startRootTransition(Animation animation, Runnable finish) {
        rootTransition = animation;
        finishRootTransition = finish;
        animation.setOnFinished(event -> {
            rootTransition = null;
            finishRootTransition = null;
            finish.run();
        });
        animation.play();
    }

    private void finishPendingRootTransition() {
        if (rootTransition != null) {
            rootTransition.stop();
            rootTransition = null;
        }
        if (finishRootTransition != null) {
            Runnable finish = finishRootTransition;
            finishRootTransition = null;
            finish.run();
        }
    }

    private void startContentTransition(Animation animation, Runnable finish) {
        contentTransition = animation;
        finishContentTransition = finish;
        animation.setOnFinished(event -> {
            contentTransition = null;
            finishContentTransition = null;
            finish.run();
        });
        animation.play();
    }

    private void finishPendingContentTransition() {
        if (contentTransition != null) {
            contentTransition.stop();
            contentTransition = null;
        }
        if (finishContentTransition != null) {
            Runnable finish = finishContentTransition;
            finishContentTransition = null;
            finish.run();
        }
    }

    private void loadScoresInto(MainMenuView menu) {
        try {
            menu.setScores(menuController.loadTopScores());
        } catch (IOException exception) {
            menu.showScoresError("can't read high scores");
        }
    }
}
