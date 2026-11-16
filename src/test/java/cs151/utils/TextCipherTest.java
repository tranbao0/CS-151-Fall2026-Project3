package cs151.utils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class TextCipherTest {
    private final TextCipher cipher = new TextCipher("blackjack-save");

    @Test
    void decryptsWhatItEncrypts() throws UnreadableTextException {
        String text = "QueenHeart8|Bảo=p:a#s\\s\n";

        assertEquals(text, cipher.decrypt(cipher.encrypt(text)));
        assertNotEquals(cipher.encrypt(text), cipher.encrypt(text));
    }

    @Test
    void rejectsTamperedText() {
        char[] encrypted = cipher.encrypt("QueenHeart8").toCharArray();
        encrypted[20] = encrypted[20] == 'A' ? 'B' : 'A';

        assertThrows(UnreadableTextException.class, () -> cipher.decrypt(new String(encrypted)));
        assertThrows(UnreadableTextException.class, () -> cipher.decrypt("not encrypted"));
        assertThrows(UnreadableTextException.class, () -> cipher.decrypt(null));
    }

    @Test
    void rejectsTextEncryptedForAnotherPurpose() {
        String accounts = new TextCipher("user-accounts").encrypt("Bao=password");

        assertThrows(UnreadableTextException.class, () -> cipher.decrypt(accounts));
    }
}
