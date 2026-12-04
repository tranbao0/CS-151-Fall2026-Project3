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
- `cs151.manager.games`: the shared game and game-session interfaces.
- `cs151.manager.login`: the Log In and Create Account screen.
- `cs151.manager.menu`: the main menu, toolbar, and game navigation controller.
- `cs151.manager.scores`: high score records, rules, and the score file.
- `cs151.ui`: the shared look (colors, fonts, paper background, and stylesheet).
- `cs151.utils`: a shared symmetric cipher (AES-GCM) for saved text.
- Each game lives in its own package.

Model classes keep their fields private.
Game logic has no JavaFX code, so it can be unit tested.
File access stays in its own classes.

Saved files:

- `user_accounts.txt` holds the accounts. The whole file is encrypted with the shared cipher.
- `high_scores.txt` holds one best score per player for each game. A player who has not played a game starts at 1000.

Username rules:

- 3 to 16 characters: letters, numbers, `_`, `-`, `.`, and single spaces between words.
- Names ignore case, so "Bao" and "bao" are the same player.
- A new name that looks like an existing name (for example `I` and `l`, or `0` and `O`) is rejected.

**Installation Instructions:**

Install JDK 21 and set `JAVA_HOME` to the JDK installation directory.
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

1. Log in with your username and password, then select **LET ME IN**.
2. New players select **new? make an account**, fill in a username, a password, and the password again, then select **SIGN ME UP**.
3. The main menu shows the top 5 high scores across all players and games, and the game tiles.
4. Select a game to play it with its own background music track.
5. Use the toolbar to return to **MAIN MENU**, mute or unmute **MUSIC**, or **LOG OUT**.

The application saves `user_accounts.txt` and `high_scores.txt` in the folder it starts from.

Demo video: the link is added with the final submission.

**Contributions:**

Nam: Snake game

Angelica: Blackjack game

Thaneesha: Connect Four game

Bao: Game manager and UI (build setup, accounts and login, encrypted account file, shared look, main menu, high scores, toolbar, and per-game music)
