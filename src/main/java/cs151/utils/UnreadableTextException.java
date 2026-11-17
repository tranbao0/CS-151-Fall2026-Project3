package cs151.utils;

public final class UnreadableTextException extends Exception {
    private static final long serialVersionUID = 1L;

    public UnreadableTextException() {
        super("The text is not valid encrypted data.");
    }

    public UnreadableTextException(Throwable cause) {
        super("The text is not valid encrypted data.", cause);
    }
}
