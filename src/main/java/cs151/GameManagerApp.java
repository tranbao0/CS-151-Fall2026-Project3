package cs151;

import cs151.manager.accounts.AccountService;
import cs151.manager.accounts.FileAccountStore;
import cs151.manager.accounts.Username;
import cs151.manager.login.LoginController;
import cs151.manager.login.LoginView;
import cs151.ui.PaperPane;
import cs151.ui.Zine;
import java.nio.file.Path;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.stage.Stage;

public class GameManagerApp extends Application {
    @Override
    public void start(Stage stage) {
        Zine.loadFonts();
        PaperPane paper = new PaperPane();
        LoginView view = new LoginView();
        paper.getChildren().add(view);
        Scene scene = new Scene(paper, 960, 600);
        scene.getStylesheets().add(Zine.stylesheet());
        AccountService accounts = new AccountService(new FileAccountStore(Path.of("user_accounts.txt")));
        new LoginController(view, accounts, username -> showPlayer(scene, username));
        stage.setScene(scene);
        stage.setTitle("Some Classic Games");
        stage.show();
        // The window size includes the title bar and frame, so the minimum is read after show.
        stage.setMinWidth(stage.getWidth());
        stage.setMinHeight(stage.getHeight());
    }

    private static void showPlayer(Scene scene, Username username) {
        PaperPane paper = new PaperPane();
        Label name = new Label(username.displayName());
        name.setId("player-name");
        name.getStyleClass().add("login-heading");
        paper.getChildren().add(name);
        scene.setRoot(paper);
    }
}
