package cs151.blackjack;

// Thrown when a pasted save string cannot be read.
public class InvalidSaveException extends Exception {
    private static final long serialVersionUID = 1L;

    public InvalidSaveException() {
        super("That save string is not valid.");
    }

    public InvalidSaveException(Throwable cause) {
        super("That save string is not valid.", cause);
    }
}
