package ma.argancoop.core.security;

import org.springframework.security.crypto.bcrypt.BCrypt;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.Arrays;
import java.util.Base64;

/**
 * Dual-mode password hasher:
 * - Default: PBKDF2WithHmacSHA512 (600k iterations) for new passwords
 * - Legacy detection: BCrypt ($2a$) for backward compatibility with migrated hashes
 */
@Component
public class PasswordHasher {

    private static final int ITERATIONS  = 600_000;
    private static final int KEY_LENGTH  = 512;
    private static final String ALGORITHM = "PBKDF2WithHmacSHA512";
    private static final int SALT_LENGTH = 32;
    private static final SecureRandom RANDOM = new SecureRandom();

    /** Hash a new password using PBKDF2. Clears the char[] after use. */
    public String hash(char[] password) {
        byte[] salt = new byte[SALT_LENGTH];
        RANDOM.nextBytes(salt);
        byte[] hash = computeHash(password, salt);
        String result = Base64.getEncoder().encodeToString(salt)
                + ":" + Base64.getEncoder().encodeToString(hash);
        clearArray(password);
        return result;
    }

    /**
     * Verify a password against a stored hash.
     * Supports both PBKDF2 (salt:hash) and BCrypt ($2a$...) formats.
     */
    public boolean verify(char[] password, String stored) {
        if (stored == null || stored.isBlank()) return false;

        // BCrypt hash detection
        if (stored.startsWith("$2a$") || stored.startsWith("$2b$") || stored.startsWith("$2y$")) {
            boolean result = BCrypt.checkpw(new String(password), stored);
            clearArray(password);
            return result;
        }

        // PBKDF2 hash: "base64salt:base64hash"
        String[] parts = stored.split(":", 2);
        if (parts.length != 2) {
            clearArray(password);
            return false;
        }
        try {
            byte[] salt = Base64.getDecoder().decode(parts[0]);
            byte[] expectedHash = Base64.getDecoder().decode(parts[1]);
            byte[] actualHash = computeHash(password, salt);
            clearArray(password);
            return slowEquals(actualHash, expectedHash);
        } catch (Exception e) {
            clearArray(password);
            return false;
        }
    }

    /** Constant-time byte array comparison to prevent timing attacks. */
    private boolean slowEquals(byte[] a, byte[] b) {
        if (a.length != b.length) return false;
        int diff = 0;
        for (int i = 0; i < a.length; i++) diff |= a[i] ^ b[i];
        return diff == 0;
    }

    private byte[] computeHash(char[] password, byte[] salt) {
        try {
            PBEKeySpec spec = new PBEKeySpec(password, salt, ITERATIONS, KEY_LENGTH);
            SecretKeyFactory factory = SecretKeyFactory.getInstance(ALGORITHM);
            byte[] hash = factory.generateSecret(spec).getEncoded();
            spec.clearPassword();
            return hash;
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new RuntimeException("Password hashing failed", e);
        }
    }

    private void clearArray(char[] arr) {
        if (arr != null) Arrays.fill(arr, '\0');
    }
}
