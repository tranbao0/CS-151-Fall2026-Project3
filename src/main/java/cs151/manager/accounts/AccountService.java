package cs151.manager.accounts;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Objects;
import java.util.Optional;

public final class AccountService {
    private final AccountStore store;

    public AccountService(AccountStore store) {
        this.store = Objects.requireNonNull(store);
    }

    public CreateAccountResult createAccount(String username, String password) throws IOException {
        if (isMissing(username) || isMissing(password)) {
            return CreateAccountResult.MISSING_FIELDS;
        }
        Optional<Username> name = Username.parse(username);
        if (name.isEmpty()) {
            return CreateAccountResult.INVALID_USERNAME;
        }
        if (!StandardCharsets.UTF_8.newEncoder().canEncode(password)) {
            return CreateAccountResult.INVALID_PASSWORD;
        }
        return store.create(new Account(name.get(), password))
                ? CreateAccountResult.CREATED
                : CreateAccountResult.USERNAME_TAKEN;
    }

    public LoginResult logIn(String username, String password) throws IOException {
        if (isMissing(username) || isMissing(password)) {
            return LoginResult.failed(LoginResult.Status.MISSING_FIELDS);
        }
        Optional<Username> name = Username.parse(username);
        Optional<Account> account = name.isPresent() ? store.find(name.get()) : Optional.empty();
        return account.filter(found -> found.password().equals(password))
                .map(found -> LoginResult.loggedIn(found.username()))
                .orElseGet(() -> LoginResult.failed(LoginResult.Status.WRONG_CREDENTIALS));
    }

    private static boolean isMissing(String value) {
        return value == null || value.isBlank();
    }
}
