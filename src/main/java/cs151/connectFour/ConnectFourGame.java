package cs151.connectFour;


// some unnecesary inserts here - check and fix
import java.util.ArrayList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.input.MouseEvent;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.GridPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.layout.VBox;
import javafx.scene.layout.StackPane;
import javafx.scene.control.Label;


public class ConnectFourGame {
    // Used similar layout to class Example of TicTacToe, since I need to use a grid for Connect Four as well
    private final GridPane grid;
    private final Circle[][] cells = new Circle[6][7]; // I want to keep this as I reference the game logic
    private boolean mousePlayer = true; // if false then keyboardPlayer
    private final VBox[] vbox = new VBox[7]; // This will store the individual pieces dropped in each column
    private final StackPane[] stackPanes = new StackPane[7]; // This is what the grid will actually have, and be clicked on
    private final ConnectFour game;
    private int currentCol = 0;
    private Label label;
    private final VBox entireView;


    // Set up View here, and then put it in ??




    public ConnectFourGame(){
        this.game = new ConnectFour();
        this.grid = new GridPane();
        this.grid.setPrefSize(700, 600); // width first - meaning columns wide, then height, meaning rows long
        this.setUpBoard();
        this.label = new Label ("Connect 4 Game");
        this.entireView = this.setUpEntireView();
        changeLabel(mousePlayer);
    }

    public GridPane getGrid(){ // for the Scene in main
        return grid;
    }

    public VBox setUpEntireView(){
        VBox view = new VBox((10));
        view.getChildren().addAll(label, grid);
        view.setAlignment(Pos.CENTER);
        view.setPadding(new Insets(20));
        return view;
        
    }

    public VBox getEntireView(){
        return entireView;
    }


    public void changeLabel(boolean mousePlayer){
        if (mousePlayer){
            label.setText("Player 1 (Mouse) Turn");
            return;
        }
        label.setText("Player 2 (Keyboard) Turn");
    }


    public void setUpBoard(){
        grid.setStyle("-fx-background-color: aliceblue;"); // Setting background color

        for (int x = 0; x < 7; x++){
            vbox[x] = new VBox(10);
            vbox[x].setPadding(new Insets(10));
            for (int j = 0; j < 6; j++){
                cells[j][x] = new Circle (35); // just want outline now, will change as player moves
                cells[j][x].setFill(Color.WHITE);
                vbox[x].getChildren().add(cells[j][x]);
            }
        }
        for (int x = 0; x < 7; x++){
             final int currCol = x; // lambda expression for setOnMouseClicked requires final variable
            stackPanes[currCol] = new StackPane(vbox[x]);
            stackPanes[currCol].setStyle("-fx-background-color: lightblue;");
            
            
            // add hover enter and exit for MOUSE
            // we want to make sure that keyboard users DO NOT get access to hover - so we will do checks to make sure it is a mouse Player
            stackPanes[currCol].setOnMouseEntered(e -> {
                if (mousePlayer) {
                    stackPanes[currCol].setStyle("-fx-background-color: lightblue; -fx-border-color: blue;");
                }
            }); // highlight
            stackPanes[currCol].setOnMouseExited(e -> {
                if (mousePlayer) {
                    stackPanes[currCol].setStyle("-fx-background-color: lightblue; -fx-border-color: lightblue;");
                }
            }); // unhighlight
            // add mouse click
            stackPanes[currCol].setOnMouseClicked(e -> {
                if (mousePlayer) {
                    handleClick(e, currCol);
                }
            }); // now we will handle the click
        
            
            grid.add(stackPanes[currCol], currCol, 0); // we will have different columns but only one row @ 0

            // NOTE --> It seems that it is better to handle arrow key requirements along with the scene established; based on a StackOverflow post
        }
    }

    public void handleClick(MouseEvent e, int col){ // since this is Click, it will have to be mousePlayer
        if (mousePlayer){
            move(col);
            stackPanes[col].setStyle("-fx-background-color: lightblue; -fx-border-color: lightblue;"); // to unhighlight, else it stays highlighted even after move (when switch happens)

        }
    }



    public void move(int col){
        int curPlayer = 1;
        Color color = Color.RED;
        if (!mousePlayer){
            curPlayer = 2;
            color = Color.YELLOW;
        }
        if(game.canPlace(game.getBoard(), col)){
            
            int [] loc = game.oneMove(game.getBoard(), col, curPlayer);
            int row = loc[0];
            int column = loc[1];
            cells[row][column].setFill(color);
            stackPanes[col].setStyle("-fx-background-color: lightblue; -fx-border-color: lightblue;"); // to unhighlight, else it stays highlighted even after move (when switch happens)
            
            if (game.getWinner() == curPlayer){
            
            int[] winRows = game.getWinRows();
            int[] winCols = game.getWinCols();
            cells[winRows[0]][winCols[0]].setFill(Color.GREEN);
            cells[winRows[1]][winCols[1]].setFill(Color.GREEN);
            cells[winRows[2]][winCols[2]].setFill(Color.GREEN);
            cells[winRows[3]][winCols[3]].setFill(Color.GREEN);
            showDialog("Player " + curPlayer + " won!");
            return;

            }
            else if (game.getTie()){
                showDialog("The game is tied.");
                return;
            }
            mousePlayer = !mousePlayer;
            changeLabel(mousePlayer);




        }
        return;

    }

    public void handleKey (KeyEvent event){
        // Can implement a wraparound, but choosing not to for simpler execution
        if (!mousePlayer){
            switch (event.getCode()){
                case LEFT:
                    stackPanes[currentCol].setStyle("-fx-background-color: lightblue; -fx-border-color: lightblue;");
                    if (currentCol > 0){
                        currentCol--;
                    }
                    else {
                        currentCol = 0;
                    }
                    stackPanes[currentCol].setStyle("-fx-background-color: lightblue; -fx-border-color: blue;");
                    break;
                case RIGHT:
                    stackPanes[currentCol].setStyle("-fx-background-color: lightblue; -fx-border-color: lightblue;");
                    if (currentCol < 6){
                        currentCol++;
                    }
                    else {
                        currentCol = 6;
                    }
                    stackPanes[currentCol].setStyle("-fx-background-color: lightblue; -fx-border-color: blue;");
                    
                    break;
                case ENTER:
                    move(currentCol);
                    stackPanes[currentCol].setStyle("-fx-background-color: lightblue; -fx-border-color: lightblue;"); // to unhighlight, else it stays highlighted even after move (when switch happens)
            
                    break;

                default:
                    break;
        }
    }
}

    public void showDialog(String text){
        ArrayList<String> options = new ArrayList<>();
        options.add("Restart");
        options.add("Exit");
        ChoiceDialog<String> dialog = new ChoiceDialog<>("Exit", options);
        dialog.setTitle("Game over.");
        dialog.setHeaderText(text);
        dialog.setContentText("Pick an Option");
        dialog.showAndWait().ifPresent(response -> {
            if (response.equals("Restart")){
                // call a method that resets the board and logic
                reset();
                // figure out how to save "high scores"? probably just saving number of wins for each player?
            }
            else if (response.equals("Exit")){
                // Figure out how to get to main page

            }
            else {
                reset(); // incase the user clicks x or somehow removes the dialog box, it will just reset anyways
            }
        });
    }

    public void reset(){
        for (int x = 0; x < 7; x++){
            for (int j = 0; j < 6; j++){
                cells[j][x].setFill(Color.WHITE);
                game.getBoard()[j][x] = 0;
            }
        }
        currentCol = 0;
        mousePlayer = true;
        game.setTie(false);
        game.setWinner(0);
        changeLabel(true);
        game.setWinCols();
        game.setWinRows();


    }



}
