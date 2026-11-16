package cs151.manager.accounts;

import java.util.Optional;

public record LoginResult(Status status, Optional<Username> username) {
    public enum Status {
        LOGGED_IN,
        MISSING_FIELDS,
        WRONG_CREDENTIALS
    }

    static LoginResult loggedIn(Username username) {
        return new LoginResult(Status.LOGGED_IN, Optional.of(username));
    }

    static LoginResult failed(Status status) {
        return new LoginResult(status, Optional.empty());
    }
}
