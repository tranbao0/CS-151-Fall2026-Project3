package cs151.blackjack;

import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

// Draws one card: a white rounded rectangle with the rank and suit, or a blue back if face down.
public final class CardView extends StackPane {
    private static final double WIDTH = 46;
    private static final double HEIGHT = 66;

    public CardView(Card card, boolean faceDown) {
        Rectangle shape = new Rectangle(WIDTH, HEIGHT);
        shape.setArcWidth(10);
        shape.setArcHeight(10);
        shape.setStroke(Color.web("#1d1d1d"));
        shape.setStrokeWidth(2);

        if (faceDown) {
            shape.setFill(Color.web("#2b59ff"));
            getChildren().add(shape);
        } else {
            shape.setFill(Color.WHITE);
            Label text = new Label(card.toString());
            // "System" font is used so the suit symbols always show up.
            text.setFont(Font.font("System", FontWeight.BOLD, 17));
            // An inline style is used because the team stylesheet sets every label's color.
            text.setStyle("-fx-text-fill: " + (card.getSuit().isRed() ? "#d62839;" : "#1d1d1d;"));
            getChildren().addAll(shape, text);
        }
    }
}
