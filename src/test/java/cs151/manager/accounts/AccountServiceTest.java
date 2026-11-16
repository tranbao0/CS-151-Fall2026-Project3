package cs151.manager.accounts;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import cs151.utils.TextCipher;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class AccountServiceTest {
    @TempDir
    Path directory;

    private Path accountFile() {
        return directory.resolve("user_accounts.txt");
    }

    private AccountService openAccounts() {
        return new AccountService(new FileAccountStore(accountFile()));
    }

    private static void assertLoggedIn(LoginResult result) {
        assertStatus(LoginResult.Status.LOGGED_IN, result);
    }

    private static void assertStatus(LoginResult.Status expected, LoginResult result) {
        assertEquals(expected, result.status());
    }

    @Test
    void usernameIgnoresCaseAndSurroundingSpacesButKeepsItsDisplayName() throws IOException {
        openAccounts().createAccount(" Bao ", "password");

        LoginResult result = openAccounts().logIn("bAO ", "password");
        assertEquals("Bao", result.username().orElseThrow().displayName());
        assertEquals(CreateAccountResult.USERNAME_TAKEN, openAccounts().createAccount("BAO", "other"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"KIM", "AIex", "A1ex", "Arnie", "B0b", "Awvy", "VVendy"})
    void rejectsNamesThatLookLikeAnExistingName(String lookalike) throws IOException {
        for (String name : new String[] {"Kim", "Alex", "Amie", "Bob", "Avwy", "Wendy"}) {
            openAccounts().createAccount(name, "password");
        }

        assertEquals(CreateAccountResult.USERNAME_TAKEN, openAccounts().createAccount(lookalike, "other"));
    }

    @Test
    void acceptsClearlyDifferentNames() throws IOException {
        openAccounts().createAccount("Ian", "password");
        openAccounts().createAccount("Clara", "password");

        assertEquals(CreateAccountResult.CREATED, openAccounts().createAccount("Lan", "password"));
        assertEquals(CreateAccountResult.CREATED, openAccounts().createAccount("Dara", "password"));
    }

    @Test
    void usernameWithInnerSpaceSurvivesReopeningTheStore() throws IOException {
        openAccounts().createAccount("Bao Nam", "password");

        LoginResult result = openAccounts().logIn("bao nam", "password");
        assertEquals("Bao Nam", result.username().orElseThrow().displayName());
    }

    @ParameterizedTest
    @ValueSource(strings = {"Bo", "ABCDEFGHIJKLMNOPQ", "B\u1EA3o", "Bao\u200B", "Bao\u00A0", "Bao  Nam", "Bao\tNam"})
    void rejectsUsernamesOutsideTheAllowedCharacters(String username) throws IOException {
        assertEquals(CreateAccountResult.INVALID_USERNAME, openAccounts().createAccount(username, "password"));
    }

    @Test
    void accountSurvivesReopeningTheStore() throws IOException {
        assertEquals(CreateAccountResult.CREATED, openAccounts().createAccount("Bao", "password"));

        assertLoggedIn(openAccounts().logIn("Bao", "password"));
    }

    @Test
    void rejectsWrongPasswordAndUnknownUser() throws IOException {
        AccountService accounts = openAccounts();
        accounts.createAccount("Bao", "password");

        assertStatus(LoginResult.Status.WRONG_CREDENTIALS, accounts.logIn("Bao", "wrong"));
        assertStatus(LoginResult.Status.WRONG_CREDENTIALS, accounts.logIn("Unknown", "password"));
    }

    @Test
    void duplicateUsernameKeepsTheOriginalPassword() throws IOException {
        openAccounts().createAccount("Bao", "original");

        assertEquals(CreateAccountResult.USERNAME_TAKEN, openAccounts().createAccount("Bao", "replacement"));
        assertLoggedIn(openAccounts().logIn("Bao", "original"));
    }

    @Test
    void creatingAnotherAccountKeepsExistingAccounts() throws IOException {
        openAccounts().createAccount("Bao", "first");
        openAccounts().createAccount("Nam", "second");

        assertLoggedIn(openAccounts().logIn("Bao", "first"));
        assertLoggedIn(openAccounts().logIn("Nam", "second"));
    }

    @Test
    void preservesPasswordCharactersThatTheFileFormatEscapes() throws IOException {
        String password = " p=a:s#s!\\ B\u1EA3o ";
        openAccounts().createAccount("Bao", password);

        assertLoggedIn(openAccounts().logIn("Bao", password));
    }

    @Test
    void reportsMissingFieldsWithoutWritingTheFile() throws IOException {
        AccountService accounts = openAccounts();

        assertEquals(CreateAccountResult.MISSING_FIELDS, accounts.createAccount(" ", "password"));
        assertEquals(CreateAccountResult.MISSING_FIELDS, accounts.createAccount("Bao", null));
        assertStatus(LoginResult.Status.MISSING_FIELDS, accounts.logIn("", "password"));
        assertEquals(false, Files.exists(accountFile()));
    }

    @ParameterizedTest
    @ValueSource(strings = {"broken=\\uZZZZ", "Bao=", "Bao=one\nbao=two", "Bao=one\nBao=two", "Bo=password"})
    void damagedFileIsReportedAndKept(String content) throws IOException {
        Files.writeString(accountFile(), new TextCipher("user-accounts").encrypt(content));
        String stored = Files.readString(accountFile());

        assertThrows(IOException.class, () -> openAccounts().createAccount("New", "password"));
        assertEquals(stored, Files.readString(accountFile()));
    }

    @Test
    void accountFileHidesUsernamesAndPasswords() throws IOException {
        openAccounts().createAccount("Bao_Tran", "secret-password");

        String stored = Files.readString(accountFile());
        assertEquals(false, stored.contains("Bao_Tran") || stored.contains("secret-password"));
    }

    @Test
    void unencryptedOrTamperedFileIsReportedAndKept() throws IOException {
        Files.writeString(accountFile(), "Bao=password");

        assertThrows(IOException.class, () -> openAccounts().logIn("Bao", "password"));
        assertEquals("Bao=password", Files.readString(accountFile()));
    }
}
