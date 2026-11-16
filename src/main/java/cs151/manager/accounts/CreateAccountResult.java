package cs151.manager.accounts;

public enum CreateAccountResult {
    CREATED,
    MISSING_FIELDS,
    INVALID_USERNAME,
    INVALID_PASSWORD,
    USERNAME_TAKEN
}
