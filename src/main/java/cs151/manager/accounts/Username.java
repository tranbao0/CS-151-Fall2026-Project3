package cs151.manager.accounts;

import java.util.Locale;
import java.util.Optional;
import java.util.regex.Pattern;

public record Username(String displayName) {
    public static final int MIN_LENGTH = 3;
    public static final int MAX_LENGTH = 16;

    private static final Pattern ALLOWED =
            Pattern.compile("[A-Za-z0-9_.-]+( [A-Za-z0-9_.-]+)*");

    public Username {
        if (!isValid(displayName)) {
            throw new IllegalArgumentException("Invalid username.");
        }
    }

    public static Optional<Username> parse(String input) {
        if (input == null) {
            return Optional.empty();
        }
        String trimmed = input.strip();
        return isValid(trimmed) ? Optional.of(new Username(trimmed)) : Optional.empty();
    }

    public String key() {
        return displayName.toLowerCase(Locale.ROOT);
    }

    public boolean conflictsWith(Username other) {
        return matches(other) || lookalikeKey().equals(other.lookalikeKey());
    }

    private String lookalikeKey() {
        StringBuilder folded = new StringBuilder(displayName.length());
        for (char c : displayName.toCharArray()) {
            folded.append(switch (c) {
                case 'I', '1' -> "l";
                case 'O', '0' -> "o";
                case 'W' -> "VV";
                default -> String.valueOf(c);
            });
        }
        return folded.toString()
                .replace("w", "vv")
                .replace("rn", "m")
                .replace("cl", "d");
    }

    public boolean matches(Username other) {
        return key().equals(other.key());
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof Username username && matches(username);
    }

    @Override
    public int hashCode() {
        return key().hashCode();
    }

    private static boolean isValid(String name) {
        return name != null
                && name.length() >= MIN_LENGTH
                && name.length() <= MAX_LENGTH
                && ALLOWED.matcher(name).matches();
    }
}
