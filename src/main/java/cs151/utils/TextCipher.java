package cs151.utils;

import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

public final class TextCipher {
    private static final String TRANSFORMATION = "AES/GCM/NoPadding";
    private static final int IV_LENGTH = 12;
    private static final int TAG_BITS = 128;
    private static final byte[] KEY = Base64.getDecoder().decode("q3Jb0Wc7t1mZyQe8Rk2VnA==");

    private final SecureRandom random = new SecureRandom();
    private final SecretKeySpec key = new SecretKeySpec(KEY, "AES");
    private final byte[] purpose;

    public TextCipher(String purpose) {
        if (purpose == null || purpose.isBlank()) {
            throw new IllegalArgumentException("A cipher needs a purpose label.");
        }
        this.purpose = purpose.getBytes(StandardCharsets.UTF_8);
    }

    public String encrypt(String plainText) {
        try {
            byte[] iv = new byte[IV_LENGTH];
            random.nextBytes(iv);
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.ENCRYPT_MODE, key, new GCMParameterSpec(TAG_BITS, iv));
            cipher.updateAAD(purpose);
            byte[] encrypted = cipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(
                    ByteBuffer.allocate(iv.length + encrypted.length).put(iv).put(encrypted).array());
        } catch (GeneralSecurityException exception) {
            throw new IllegalStateException("AES-GCM is not available.", exception);
        }
    }

    public String decrypt(String cipherText) throws UnreadableTextException {
        if (cipherText == null) {
            throw new UnreadableTextException();
        }
        try {
            byte[] data = Base64.getDecoder().decode(cipherText.replaceAll("\\s", ""));
            if (data.length <= IV_LENGTH) {
                throw new UnreadableTextException();
            }
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(TAG_BITS, data, 0, IV_LENGTH));
            cipher.updateAAD(purpose);
            byte[] plain = cipher.doFinal(data, IV_LENGTH, data.length - IV_LENGTH);
            return StandardCharsets.UTF_8.newDecoder()
                    .decode(ByteBuffer.wrap(plain))
                    .toString();
        } catch (IllegalArgumentException | GeneralSecurityException
                | CharacterCodingException exception) {
            throw new UnreadableTextException(exception);
        }
    }
}
