package cs151.connectFour;

import java.util.Scanner;

public class ConnectFour {
    private boolean tie;
    private int winner; // if 0 then no winner, if 1 then player 1 wins, if player 2 then player 2 wins
    private int [][] board;
    private int [] winRows;
    private int [] winCols;
    //private boolean validMove; // true - valid, false - invalid

    /*
    Default Values
    tie = false;
    winner = 0;
    validMove = false;
     */

    public ConnectFour(){
        this.tie = false;
        this.winner = 0;
        this.board = new int[6][7];
        this.winRows = new int[4];
        this.winCols = new int[4];
    }

public static void main(String [] args){

    // Delete main method later

    ConnectFour game = new ConnectFour();

    // Standard Connect Four game is 6 rows and 7 columns

    /*

    - Chose to do int 2D array
    - can have no entries represented by int value 0
    - Player 1 is represented by int value 1
    - Player 2 is represented by int value 2

    */

    int [][] board = new int [6][7]; // all values should be initialized to 0 already

    game.play(board);


}




// Will delete this method later

public  void printBoard(int [][] board){
    for (int i = 0; i < board.length; i++){
        for (int j =0; j < board[i].length; j ++){
            System.out.print(board[i][j] + "  ");
        }
        System.out.println(" ");
        System.out.println();
    }
}


// Checking if a  piece can be placed
public boolean canPlace(int [][] board, int col){

    // traverse to the row that has the first 0 in the column (from the bottom-up [5-->0] and say yes if 0 is present)
    if (col < 0 || col >= 7){
        return false; // just a out of bounds check
    }
    for (int row = board.length-1; row >= 0; row--){
        if (board[row][col] == 0){
            return true; // 0 found, so we can place
        }
    }
    return false; // Situation: If the column is full, then we return false
}

// Actually placing a piece, will return area that it was placed, for use in JavaFX
public int[] place(int [][] board, int col, int player){
    int [] location = new int[2];
    
    // traverse to the row that has the first 0 in the column (from the bottom-up [5-->0] and say yes if piece is placed)

    for (int row = board.length - 1; row >= 0; row--){
        if (board[row][col] == 0){
            board[row][col] = player;
            location[0] = row;
            location[1] = col;
            return location;
        }
    }
    

    location[0] = 100; // purposely set it out of bounds; not placed
    location[1] = 100;

    return location;
}


// Check if a player has won
public boolean checkWin(int [][] board, int player){
    
    // Horizontal Check

    for (int row = 0; row < board.length; row++){

        for (int col = 0; col < board[row].length - 3; col++){
            if (board[row][col] == player && board[row][col+1] == player && board[row][col+2] == player && board[row][col+3] == player) {
                winner = player;
                winRows[0] = row;
                winRows[1] = row;
                winRows[2] = row;
                winRows[3] = row;
                winCols[0] = col;
                winCols[1] = col + 1;
                winCols[2] = col + 2;
                winCols[3] = col + 3;

                return true; // there are 4 pieces in a row (horizontally)
            }
        }

    }

    // Vertical Check

    for (int row = 0; row < board.length - 3;  row++) {
        for (int col = 0; col < board[row].length; col++) {
            if (board[row][col] == player && board[row+1][col] == player && board[row+2][col] == player && board[row+3][col] == player) {
                winner = player;
                winRows[0] = row;
                winRows[1] = row + 1;
                winRows[2] = row + 2;
                winRows[3] = row + 3;
                winCols[0] = col;
                winCols[1] = col;
                winCols[2] = col;
                winCols[3] = col;
                return true; // there are 4 pieces in a row (vertically)
        }
        }
    }

    // Diagonal Check (starting from top left to bottom right)
    for (int row=0; row<board.length-3; row++){
        for (int col=0; col<board[row].length-3; col++){
            if(board[row][col] == player && board[row+1][col+1] == player && board[row+2][col+2] == player && board[row+3][col+3] == player){
                winner = player;
                winRows[0] = row;
                winRows[1] = row + 1;
                winRows[2] = row + 2;
                winRows[3] = row + 3;
                winCols[0] = col;
                winCols[1] = col + 1;
                winCols[2] = col + 2;
                winCols[3] = col + 3;
                return true;
            }
        }
    }

    // Diagonal Check (starting from bottom left to top right)
    for (int row=3; row<board.length; row++){
        for(int col=0; col<board[row].length-3; col++){
            if(board[row][col]==player && board[row-1][col+1]==player && board[row-2][col+2]==player && board[row-3][col+3]==player){
                winner = player;
                winRows[0] = row;
                winRows[1] = row - 1;
                winRows[2] = row - 2;
                winRows[3] = row - 3;
                winCols[0] = col;
                winCols[1] = col + 1;
                winCols[2] = col + 2;
                winCols[3] = col + 3;
                return true;
            }
            }
        }


        return false; // no four in a row
    }

    // if the board is full, then there is a tie
    public boolean isFull(int [][] board){
        for (int i = 0; i < board.length; i++){
            for (int j =0; j < board[i].length; j++){
                if (board[i][j] == 0) {
                    tie = false;
                    return false; // still an empty space present
                }
        }

    }
    tie = true;
    return true; // the game ends in a tie -- entire board is full

    }

    public int[] oneMove(int [][] board, int col, int player){

        int [] loc = place(board, col, player);
        if (checkWin(board, player)){
            winner = player; // can remove line because it is set earlier
            return loc;
        }
        else if (isFull(board)){
            tie = true; // can remove line because it is set earlier
        }
        return loc; // just means that the game must go on
    }






    public boolean play(int[][] board) {
        

        try (Scanner sc = new Scanner(System.in)) { // Open scanner with a try with resources for closing at the end
            int player = 1;
            printBoard(board);
            
            while (!isFull(board)) {

                System.out.println("Player " + player + " is playing right now.");
                System.out.println("Enter a column number from 0-6");

                int colChosen = sc.nextInt();
                boolean valid = canPlace(board, colChosen);

                // Incase the user keeps choosing an incorrect column
                while (!valid){
                    System.out.println("The column you chose is not available. Please choose again.");
                    colChosen = sc.nextInt();
                    valid = canPlace(board, colChosen);
                }
                
                if (valid) {
                    place(board, colChosen, player);
                    printBoard(board);
                    boolean win = checkWin(board, player);
                    if (win){

                        System.out.println("Great job player " + player + " you won!");
                        return true;
                    }
                    // printBoard(board);
                    System.out.println();
                }

                // Switching the players here
                // I earlier tried a system where both players were in the while loop - but this became too complicated
                // Easier to switch it in the loop
                if (player == 1){
                    player = 2;
                }
                else {
                    player = 1;
                }
            }
        
            System.out.println("Tie!");
            sc.close(); // Will this code be reached? if win
            return false;

        }
    }


    public int getWinner (){
        return winner;
    }
    public void setWinner(int winner){
        this.winner = winner;
    }
    public boolean getTie(){
        return tie;
    }
    public void setTie(boolean tie){
        this.tie = tie;
    }

    public int[][] getBoard(){ // consider later returning a copy
        return board;
    }

    public int[] getWinRows(){
        return winRows;
    }
    public int[] getWinCols(){
        return winCols;
    }

    public void setWinRows(){
        for (int i =0; i<winRows.length; i++){
            winRows[i]=0;
        }
    }
    public void setWinCols(){
        for (int i =0; i<winCols.length; i++){
            winCols[i]=0;
        }
    }
}


