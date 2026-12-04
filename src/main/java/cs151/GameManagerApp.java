package cs151;

import cs151.manager.login.LoginView;
import cs151.ui.PaperPane;
import cs151.ui.Zine;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import cs151.connectFour.*;

import cs151.snake.*;

public class GameManagerApp extends Application {
    @Override
    public void start(Stage stage) {
        Zine.loadFonts();
        PaperPane paper = new PaperPane();
        // Coding note: occassionally changes input to another view to test specific game UI
        ConnectFourGame connectView = new ConnectFourGame(); //
        paper.getChildren().add(new LoginView());
        //paper.getChildren().add(connectView.getEntireView()); //
        Scene scene = new Scene(paper, 960, 600);
        //scene.setOnKeyPressed(e -> connectView.handleKey(e)); //  need this for ConnectFour game -- !!!!
        scene.getStylesheets().add(Zine.stylesheet());
        stage.setScene(scene);
        stage.setTitle("Some Classic Games");
        stage.show();
        // The window size includes the title bar and frame, so the minimum is read after show.
        stage.setMinWidth(stage.getWidth());
        stage.setMinHeight(stage.getHeight());
    }
}
