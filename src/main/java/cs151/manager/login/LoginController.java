package cs151.manager.login;

import cs151.manager.accounts.AccountService;
import cs151.manager.accounts.LoginResult;
import cs151.manager.accounts.Username;
import java.io.IOException;
import java.util.function.Consumer;

public final class LoginController {
    private static final String MISSING_FIELDS = "fill in every field";
    private static final String FILE_ERROR = "can't open the account file";

    private final LoginView view;
    private final AccountService accounts;
    private final Consumer<Username> onLogin;
    private boolean loggedIn;

    public LoginController(LoginView view, AccountService accounts, Consumer<Username> onLogin) {
        this.view = view;
        this.accounts = accounts;
        this.onLogin = onLogin;
        view.getLoginButton().setOnAction(event -> logIn());
        view.getSignupButton().setOnAction(event -> signUp());
    }

    private void logIn() {
        if (loggedIn) {
            return;
        }
        var password = view.getPasswordField();
        try {
            LoginResult result = accounts.logIn(view.getUsernameField().getText(), password.getText());
            switch (result.status()) {
                case LOGGED_IN -> completeLogin(result.username().orElseThrow());
                case MISSING_FIELDS -> view.deny(MISSING_FIELDS);
                case WRONG_CREDENTIALS -> {
                    password.clear();
                    password.requestFocus();
                    view.deny("wrong username or password");
                }
            }
        } catch (IOException exception) {
            view.deny(FILE_ERROR);
        }
    }

    private void signUp() {
        if (loggedIn) {
            return;
        }
        String username = view.getNewUsernameField().getText();
        String password = view.getNewPasswordField().getText();
        String confirm = view.getConfirmPasswordField().getText();
        if (username.isBlank() || password.isBlank() || confirm.isBlank()) {
            view.deny(MISSING_FIELDS);
            return;
        }
        if (!password.equals(confirm)) {
            view.deny("the passwords do not match");
            return;
        }
        try {
            switch (accounts.createAccount(username, password)) {
                case CREATED -> completeLogin(Username.parse(username).orElseThrow());
                case MISSING_FIELDS -> view.deny(MISSING_FIELDS);
                case INVALID_USERNAME -> view.deny("use 3-16 letters, numbers, _ - .");
                case INVALID_PASSWORD -> view.deny("that password has a character we can't save");
                case USERNAME_TAKEN -> view.deny("that name is taken");
            }
        } catch (IOException exception) {
            view.deny(FILE_ERROR);
        }
    }

    private void completeLogin(Username username) {
        loggedIn = true;
        view.clearDenial();
        try {
            onLogin.accept(username);
        } catch (RuntimeException | Error failure) {
            loggedIn = false;
            throw failure;
        }
    }
}
