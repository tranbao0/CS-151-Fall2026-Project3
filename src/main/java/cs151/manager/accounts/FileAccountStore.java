package cs151.manager.accounts;

import java.io.IOException;
import java.io.StringReader;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Properties;
import java.util.Set;
import cs151.utils.TextCipher;
import cs151.utils.UnreadableTextException;

public final class FileAccountStore implements AccountStore {
    private final Path file;
    private final TextCipher cipher = new TextCipher("user-accounts");

    public FileAccountStore(Path file) {
        this.file = Objects.requireNonNull(file).toAbsolutePath();
    }

    @Override
    public Optional<Account> find(Username username) throws IOException {
        return readAccounts().stream().filter(account -> account.username().matches(username)).findFirst();
    }

    @Override
    public boolean create(Account account) throws IOException {
        List<Account> accounts = readAccounts();
        if (accounts.stream().anyMatch(existing -> existing.username().conflictsWith(account.username()))) {
            return false;
        }
        accounts.add(account);
        writeAccounts(accounts);
        return true;
    }

    private List<Account> readAccounts() throws IOException {
        List<Account> accounts = new ArrayList<>();
        if (Files.notExists(file)) {
            return accounts;
        }
        String stored = Files.readString(file, StandardCharsets.UTF_8);
        if (stored.isBlank()) {
            return accounts;
        }
        Properties entries = new UniqueKeyProperties();
        try {
            entries.load(new StringReader(cipher.decrypt(stored)));
        } catch (UnreadableTextException | IllegalArgumentException exception) {
            throw new IOException("Cannot read the account file.", exception);
        }
        Set<String> keys = new HashSet<>();
        for (String name : entries.stringPropertyNames()) {
            try {
                Account account = new Account(new Username(name), entries.getProperty(name));
                if (!keys.add(account.username().key())) {
                    throw new IOException("The account file contains a duplicate username.");
                }
                accounts.add(account);
            } catch (IllegalArgumentException exception) {
                throw new IOException("The account file contains an invalid account.", exception);
            }
        }
        return accounts;
    }

    private void writeAccounts(List<Account> accounts) throws IOException {
        Properties entries = new Properties();
        for (Account account : accounts) {
            entries.setProperty(account.username().displayName(), account.password());
        }
        Files.createDirectories(file.getParent());
        Path temporary = Files.createTempFile(file.getParent(), "accounts-", ".tmp");
        try {
            StringWriter text = new StringWriter();
            entries.store(text, null);
            Files.writeString(temporary, cipher.encrypt(text.toString()), StandardCharsets.UTF_8);
            try {
                Files.move(temporary, file, StandardCopyOption.ATOMIC_MOVE,
                        StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException exception) {
                Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporary);
        }
    }

    private static final class UniqueKeyProperties extends Properties {
        private static final long serialVersionUID = 1L;

        @Override
        public synchronized Object put(Object key, Object value) {
            if (containsKey(key)) {
                throw new IllegalArgumentException("The account file repeats a username.");
            }
            return super.put(key, value);
        }
    }
}
