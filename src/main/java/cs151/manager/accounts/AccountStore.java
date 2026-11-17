package cs151.manager.accounts;

import java.io.IOException;
import java.util.Optional;

public interface AccountStore {
    Optional<Account> find(Username username) throws IOException;

    boolean create(Account account) throws IOException;
}
