package cs151.manager.accounts;

import java.util.Objects;

public record Account(Username username, String password) {
    public Account {
        Objects.requireNonNull(username);
        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException("Invalid password.");
        }
    }
}
