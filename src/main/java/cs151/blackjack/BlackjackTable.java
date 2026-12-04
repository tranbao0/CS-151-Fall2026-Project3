package cs151.blackjack;

import java.util.function.IntConsumer;

import javafx.animation.PauseTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

/*
The Blackjack table screen. It only draws the game and passes button clicks to BlackjackGame.
Every time something changes, refresh() redraws the whole table from the game's state.
*/
public final class BlackjackTable extends BorderPane {
    private static final int[] CHIPS = {5, 25, 50, 100};
    private static final String ACTIVE_SEAT = "-fx-background-color: #ffd23f; -fx-border-color: #1d1d1d; -fx-border-width: 3;";
    private static final String NORMAL_SEAT = "-fx-background-color: white; -fx-border-color: #1d1d1d; -fx-border-width: 2; -fx-border-style: segments(7, 5);";

    private final BlackjackGame game;
    private final Runnable backToBlackjackMenu;
    private final IntConsumer onRoundEnd;
    private final Label turnLabel = new Label();
    private final Label statusLabel = new Label();
    private int pendingBet;
    private boolean waitingForBot;
    private boolean roundReported;
    private PauseTransition autoTurnPause;

    public BlackjackTable(BlackjackGame game, Runnable backToBlackjackMenu, IntConsumer onRoundEnd) {
        this.game = game;
        this.backToBlackjackMenu = backToBlackjackMenu;
        this.onRoundEnd = onRoundEnd;
        setPadding(new Insets(10, 20, 14, 20));

        turnLabel.getStyleClass().add("login-heading");
        statusLabel.setWrapText(true);
        statusLabel.setStyle("-fx-font-size: 15px;");
        VBox top = new VBox(4, turnLabel, statusLabel);
        top.setAlignment(Pos.CENTER);
        setTop(top);

        refresh();
    }

    // Redraws everything and, if a bot or the dealer is up next, schedules its move.
    private void refresh() {
        turnLabel.setText(game.describeTurn());
        statusLabel.setText(game.getStatus());
        setCenter(buildSeats());
        setBottom(buildControls());
        reportRoundEnd();
        scheduleAutoTurn();
    }

    // ---------- Seats ----------

    private Node buildSeats() {
        Node dealerSeat = buildSeat(game.getDealer(), game.getTurn() == BlackjackGame.DEALER_TURN, "");

        HBox playerRow = new HBox(14);
        playerRow.setAlignment(Pos.CENTER);
        for (int i = 0; i < game.getPlayers().size(); i++) {
            Player player = game.getPlayers().get(i);
            String money = "Money: $" + player.getMoney() + "   Bet: $" + player.getBet();
            playerRow.getChildren().add(buildSeat(player, game.getTurn() == i, money));
        }

        VBox seats = new VBox(14, dealerSeat, playerRow);
        seats.setAlignment(Pos.CENTER);
        seats.setPadding(new Insets(10, 0, 10, 0));
        return seats;
    }

    private Node buildSeat(Participant person, boolean isTheirTurn, String moneyText) {
        Label name = new Label(person.getName());
        name.setStyle("-fx-font-family: 'Archivo Black'; -fx-font-size: 16px;");

        HBox cards = new HBox(6);
        cards.setAlignment(Pos.CENTER);
        cards.setMinHeight(66);
        boolean isDealer = person instanceof Dealer;
        for (int i = 0; i < person.getHand().size(); i++) {
            boolean hidden = isDealer && i == 1 && game.isDealerCardHidden();
            cards.getChildren().add(new CardView(person.getHand().getCards().get(i), hidden));
        }

        VBox seat = new VBox(4, name, cards, new Label(handText(person, isDealer)));
        if (!moneyText.isEmpty()) {
            seat.getChildren().add(new Label(moneyText));
        }
        seat.setAlignment(Pos.CENTER);
        seat.setPadding(new Insets(8));
        seat.setPrefWidth(270);
        seat.setMaxWidth(270);
        boolean highlighted = isTheirTurn && game.getPhase() == GamePhase.PLAYER_TURNS;
        seat.setStyle(highlighted ? ACTIVE_SEAT : NORMAL_SEAT);
        return seat;
    }

    private String handText(Participant person, boolean isDealer) {
        Hand hand = person.getHand();
        if (hand.size() == 0) {
            return person instanceof Player && game.getPhase() == GamePhase.PLAYER_TURNS ? "Sitting out" : " ";
        }
        if (isDealer && game.isDealerCardHidden()) {
            return "Showing: " + hand.getCards().get(0).getValue();
        }
        return "Total: " + hand.getValue() + (hand.isBust() ? "  BUST" : "");
    }

    // ---------- Buttons ----------

    private Node buildControls() {
        HBox controls = new HBox(10);
        controls.setAlignment(Pos.CENTER);

        switch (game.getPhase()) {
            case BETTING:
                addBettingButtons(controls);
                break;
            case PLAYER_TURNS:
                Button hit = button("Hit", () -> game.hit());
                Button stand = button("Stand", () -> game.stand());
                hit.setDisable(!game.isHumanTurn());
                stand.setDisable(!game.isHumanTurn());
                controls.getChildren().addAll(hit, stand);
                break;
            case ROUND_OVER:
                controls.getChildren().add(button("Next Round", () -> game.startNextRound()));
                break;
            default:
                Button again = new Button("Back to Blackjack Menu");
                again.getStyleClass().add("login-button");
                again.setOnAction(event -> backToBlackjackMenu.run());
                controls.getChildren().add(again);
                break;
        }

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Button save = new Button("Save Game");
        save.getStyleClass().add("login-button");
        save.setOnAction(event -> showSaveString());
        if (game.getPhase() != GamePhase.GAME_OVER) {
            controls.getChildren().addAll(spacer, save);
        }
        return controls;
    }

    private void addBettingButtons(HBox controls) {
        int money = game.getHuman().getMoney();
        pendingBet = Math.min(pendingBet, money);
        for (int chip : CHIPS) {
            Button chipButton = new Button("+$" + chip);
            chipButton.getStyleClass().add("login-button");
            chipButton.setDisable(pendingBet + chip > money);
            chipButton.setOnAction(event -> {
                pendingBet += chip;
                refresh();
            });
            controls.getChildren().add(chipButton);
        }
        Button clear = new Button("Clear");
        clear.getStyleClass().add("login-button");
        clear.setOnAction(event -> {
            pendingBet = 0;
            refresh();
        });
        Label betLabel = new Label("Bet: $" + pendingBet);
        betLabel.setStyle("-fx-font-size: 16px;");
        Button deal = button("Deal", () -> {
            game.placeBet(pendingBet);
            pendingBet = 0;
        });
        deal.setDisable(pendingBet == 0);
        controls.getChildren().addAll(clear, betLabel, deal);
    }

    // A styled button that runs an action on the game and then redraws the table.
    private Button button(String text, Runnable action) {
        Button button = new Button(text);
        button.getStyleClass().add("login-button");
        button.setOnAction(event -> {
            action.run();
            refresh();
        });
        return button;
    }

    // ---------- Bots, saving, and scores ----------

    void stop() {
        if (autoTurnPause != null) {
            autoTurnPause.stop();
            autoTurnPause = null;
        }
        waitingForBot = false;
    }

    // Bots and the dealer move one step at a time, with a short pause so the player can follow along.
    private void scheduleAutoTurn() {
        if (!game.isAutoTurn() || waitingForBot) {
            return;
        }
        waitingForBot = true;
        autoTurnPause = new PauseTransition(Duration.seconds(0.9));
        autoTurnPause.setOnFinished(event -> {
            autoTurnPause = null;
            waitingForBot = false;
            // Stop if the player left this screen with the Main Menu button.
            if (getScene() != null) {
                game.playAutoTurn();
                refresh();
            }
        });
        autoTurnPause.play();
    }

    private void showSaveString() {
        TextArea text = new TextArea(SaveStateCodec.encode(game));
        text.setEditable(false);
        text.setWrapText(true);
        text.setPrefSize(460, 140);
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Save Game");
        alert.setHeaderText("Copy this save string. Paste it into Load Game later to continue.");
        alert.getDialogPane().setContent(text);
        alert.showAndWait();
    }

    // Tells the game manager the player's money once per finished round, for high scores.
    private void reportRoundEnd() {
        boolean roundFinished = game.getPhase() == GamePhase.ROUND_OVER || game.getPhase() == GamePhase.GAME_OVER;
        if (roundFinished && !roundReported) {
            roundReported = true;
            onRoundEnd.accept(game.getHuman().getMoney());
        } else if (!roundFinished) {
            roundReported = false;
        }
    }
}
