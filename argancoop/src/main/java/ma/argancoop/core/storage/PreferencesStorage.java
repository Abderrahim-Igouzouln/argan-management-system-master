package ma.argancoop.core.storage;

import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;
import java.util.prefs.Preferences;

@Component
public class PreferencesStorage {

    private static final String NODE = "ma/argancoop";
    private Preferences prefs;

    @PostConstruct
    public void init() {
        prefs = Preferences.userRoot().node(NODE);
    }

    public String get(String key, String defaultValue) {
        return prefs.get(key, defaultValue);
    }

    public void put(String key, String value) {
        prefs.put(key, value);
    }

    public boolean getBoolean(String key, boolean defaultValue) {
        return prefs.getBoolean(key, defaultValue);
    }

    public void putBoolean(String key, boolean value) {
        prefs.putBoolean(key, value);
    }

    public int getInt(String key, int defaultValue) {
        return prefs.getInt(key, defaultValue);
    }

    public void putInt(String key, int value) {
        prefs.putInt(key, value);
    }

    public void remove(String key) {
        prefs.remove(key);
    }
}
