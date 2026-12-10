package ma.argancoop.core.i18n;

import jakarta.annotation.PostConstruct;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import org.springframework.stereotype.Component;

import java.text.MessageFormat;
import java.util.Locale;
import java.util.ResourceBundle;

@Component
public class I18nService {

    private static final String BUNDLE_BASE = "i18n/messages";

    private final ObjectProperty<Locale> currentLocale = new SimpleObjectProperty<>(Locale.FRENCH);
    private ResourceBundle bundle;

    @PostConstruct
    public void init() {
        loadBundle();
    }

    public String get(String key, Object... args) {
        try {
            String pattern = bundle.getString(key);
            return args.length > 0 ? MessageFormat.format(pattern, args) : pattern;
        } catch (Exception e) {
            return "[" + key + "]";
        }
    }

    public boolean isArabic() {
        return "ar".equals(currentLocale.get().getLanguage());
    }

    public void switchToFrench() {
        currentLocale.set(Locale.FRENCH);
        loadBundle();
    }

    public void switchToArabic() {
        currentLocale.set(new Locale("ar", "MA"));
        loadBundle();
    }

    public void setLocale(Locale locale) {
        currentLocale.set(locale);
        loadBundle();
    }

    public Locale getCurrentLocale() {
        return currentLocale.get();
    }

    public ResourceBundle getBundle() {
        return bundle;
    }

    public ObjectProperty<Locale> localeProperty() {
        return currentLocale;
    }

    private void loadBundle() {
        bundle = ResourceBundle.getBundle(BUNDLE_BASE, currentLocale.get());
    }
}
