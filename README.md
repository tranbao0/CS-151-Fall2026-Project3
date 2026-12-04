# CS-151-Fall2026-Project3

**Overview:**

This project uses Java and JavaFX to build a game manager for Blackjack, Snake, and Connect Four.
Players create an account, log in, pick a game from the main menu, and keep a high score for each game.
Accounts and high scores stay saved after the application closes.

**Design:**

The code is split into packages by responsibility:

- `cs151`: the application launcher and the JavaFX application class.
- `cs151.manager.accounts`: accounts, username rules, and the account file.
- `cs151.manager.audio`: local MP3 music tracks and the shared music player.
- `cs151.manager.games`: the shared game interfaces and adapters that connect each game to the manager.
- `cs151.manager.login`: the Log In and Create Account screen.
- `cs151.manager.menu`: the main menu, toolbar, and game navigation controller.
- `cs151.manager.scores`: high score records, rules, and the score file.
- `cs151.ui`: the shared look (colors, fonts, paper background, and stylesheet).
- `cs151.utils`: a shared symmetric cipher (AES-GCM) for encrypted accounts and Blackjack save strings.
- `cs151.blackjack`: Blackjack game logic, computer players, encrypted save and load support, and table screens.
- `cs151.snake`: Snake game logic, board coordinates, and game view.
- `cs151.connectFour`: Connect Four game logic and two-player board view.

Model classes keep their fields private.
Game logic has no JavaFX code, so it can be unit tested.
File access stays in its own classes.

Saved data:

- `user_accounts.txt` holds the accounts.
  The whole file is encrypted with the shared cipher.
- `high_scores.txt` holds one best score per player for each game.
  A player who has not played a game starts at 1000.
- Blackjack save strings encode the full table state with the shared cipher so players can copy, paste, and resume a round.

Username rules:

- 3 to 16 characters: letters, numbers, `_`, `-`, `.`, and single spaces between words.
- Names ignore case, so "Bao" and "bao" are the same player.
- A new name that looks like an existing name (for example `I` and `l`, or `0` and `O`) is rejected.

**Installation Instructions:**

Install JDK 21.
Set `JAVA_HOME` to the JDK installation directory.
The Maven wrapper downloads Maven 3.9.11 on its first run.
Maven downloads the JavaFX and JUnit dependencies.
The first build requires an internet connection.

On Linux or macOS, build the project with:

```sh
./mvnw clean verify
```

On Windows, build the project with:

```powershell
.\mvnw.cmd clean verify
```

**Usage:**

On Linux or macOS, start the application with:

```sh
./mvnw javafx:run
```

On Windows, start the application with:

```powershell
.\mvnw.cmd javafx:run
```

1. Enter your username and password.
2. Select **LET ME IN** to open the main menu.
3. To create an account, select **new? make an account**.
4. Enter a username, a password, and the same password again.
5. Select **SIGN ME UP**.
6. Select a game tile on the main menu to play that game with its own background music track.
7. Select **MAIN MENU** on the toolbar to leave a game.
8. Select **MUSIC** on the toolbar to mute or unmute the audio.
9. Select **LOG OUT** on the toolbar to return to the login screen.

The main menu shows the top 5 high scores on the left and the game tiles on the right.

Game controls:

- **Blackjack (mouse):**
  Select **New Game** to start a new table.
  To resume a saved table, paste the save string into the text box.
  Select **Load Game**.
  Select chip buttons (`+$5`, `+$25`, `+$50`, `+$100`) to set a bet.
  Select **Clear** to reset the bet.
  Select **Deal** to start the round.
  Select **Hit** or **Stand** on your turn.
  Select **Next Round** after a round ends.
  Select **Save Game** to copy an encrypted save string.
- **Snake (keyboard):**
  Press the arrow keys to steer the snake.
  Press `Esc` to pause or resume the game.
  Press `R` to restart after game over.
- **Connect Four (mouse and keyboard):**
  On Player 1's turn, click a column to drop a token.
  On Player 2's turn, press the left and right arrow keys to pick a column.
  Press `Enter` to drop a token.
  After a win or tie, choose **Restart** or **Exit** in the dialog.

The application saves `user_accounts.txt` and `high_scores.txt` in the folder it starts from.

Demo video:
[Project 3 Demo](https://youtu.be/MuDUSlOteu4)

**Contributions:**

Nam: Snake game (movement, growth, speed increase, pause, restart, and board view)

Angelica: Blackjack game (card and deck logic, computer players, encrypted save and load state, and table screens)

Thaneesha: Connect Four game (win and tie detection, mouse and keyboard controls, column arrows, and game-over dialog)

Bao: Game manager and UI (build setup, accounts and login, encrypted account file, shared look, main menu, high scores, toolbar, per-game music, transitions, and game integration)
