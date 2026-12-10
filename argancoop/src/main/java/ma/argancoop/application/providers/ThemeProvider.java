package ma.argancoop.application.providers;

import jakarta.annotation.PostConstruct;
import javafx.scene.Scene;
import lombok.RequiredArgsConstructor;
import ma.argancoop.core.storage.PreferencesStorage;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ThemeProvider {

    private static final String KEY = "app.theme";
    private static final String LIGHT = "light";
    private static final String DARK = "dark";

    private final PreferencesStorage preferences;

    private String currentTheme = LIGHT;

    @PostConstruct
    public void init() {
        currentTheme = preferences.get(KEY, LIGHT);
    }

    public void toggleTheme() {
        if (isDark()) {
            setTheme(LIGHT);
        } else {
            setTheme(DARK);
        }
    }

    public void setTheme(String theme) {
        currentTheme = theme;
        preferences.put(KEY, theme);
    }

    public void applyTheme(Scene scene) {
        scene.getStylesheets().clear();
        scene.getStylesheets().add(getClass().getResource("/styles/main.css").toExternalForm());
        if (isDark()) {
            scene.getStylesheets().add(getClass().getResource("/styles/dark-theme.css").toExternalForm());
        }
        if (isArabic()) {
            scene.getStylesheets().add(getClass().getResource("/styles/rtl-overrides.css").toExternalForm());
        }
    }

    public boolean isDark() {
        return DARK.equals(currentTheme);
    }

    public boolean isArabic() {
        return false;
    }

    public String getCurrentTheme() {
        return currentTheme;
    }
}
