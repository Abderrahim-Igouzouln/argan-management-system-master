package ma.argancoop.core.storage;

import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.prefs.Preferences;

@Component
public class SecureCredentialStore {

    private static final String NODE = "ma/argancoop/secure";
    private static final String KEY_STORE = "encryption_key";
    private static final int GCM_IV_LENGTH = 12;
    private static final int GCM_TAG_LENGTH = 128;

    private Preferences prefs;
    private SecretKey secretKey;

    @PostConstruct
    public void init() throws Exception {
        prefs = Preferences.userRoot().node(NODE);
        String storedKey = prefs.get(KEY_STORE, null);
        if (storedKey == null) {
            KeyGenerator kg = KeyGenerator.getInstance("AES");
            kg.init(256);
            secretKey = kg.generateKey();
            prefs.put(KEY_STORE, Base64.getEncoder().encodeToString(secretKey.getEncoded()));
        } else {
            byte[] decoded = Base64.getDecoder().decode(storedKey);
            secretKey = new javax.crypto.spec.SecretKeySpec(decoded, "AES");
        }
    }

    public void save(String key, String value) throws Exception {
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        byte[] iv = new byte[GCM_IV_LENGTH];
        SecureRandom.getInstanceStrong().nextBytes(iv);
        GCMParameterSpec spec = new GCMParameterSpec(GCM_TAG_LENGTH, iv);
        cipher.init(Cipher.ENCRYPT_MODE, secretKey, spec);
        byte[] encrypted = cipher.doFinal(value.getBytes());
        byte[] combined = new byte[GCM_IV_LENGTH + encrypted.length];
        System.arraycopy(iv, 0, combined, 0, GCM_IV_LENGTH);
        System.arraycopy(encrypted, 0, combined, GCM_IV_LENGTH, encrypted.length);
        prefs.put(key, Base64.getEncoder().encodeToString(combined));
    }

    public String read(String key) throws Exception {
        String stored = prefs.get(key, null);
        if (stored == null) return null;
        byte[] combined = Base64.getDecoder().decode(stored);
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        GCMParameterSpec spec = new GCMParameterSpec(GCM_TAG_LENGTH, combined, 0, GCM_IV_LENGTH);
        cipher.init(Cipher.DECRYPT_MODE, secretKey, spec);
        byte[] decrypted = cipher.doFinal(combined, GCM_IV_LENGTH, combined.length - GCM_IV_LENGTH);
        return new String(decrypted);
    }

    public void delete(String key) {
        prefs.remove(key);
    }
}
