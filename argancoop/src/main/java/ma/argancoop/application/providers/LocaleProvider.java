package ma.argancoop.application.providers;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import ma.argancoop.core.i18n.I18nService;
import ma.argancoop.core.storage.PreferencesStorage;
import org.springframework.stereotype.Component;
import java.util.Locale;

@Component
@RequiredArgsConstructor
public class LocaleProvider {

    private static final String KEY = "app.locale";

    private final I18nService i18nService;
    private final PreferencesStorage preferences;

    @PostConstruct
    public void init() {
        String saved = preferences.get(KEY, "fr");
        if ("ar".equals(saved)) {
            i18nService.switchToArabic();
        } else {
            i18nService.switchToFrench();
        }
    }

    public void setLocale(Locale locale) {
        i18nService.setLocale(locale);
        preferences.put(KEY, locale.getLanguage());
    }

    public Locale getCurrentLocale() {
        return i18nService.getCurrentLocale();
    }

    public boolean isArabic() {
        return i18nService.isArabic();
    }
}
