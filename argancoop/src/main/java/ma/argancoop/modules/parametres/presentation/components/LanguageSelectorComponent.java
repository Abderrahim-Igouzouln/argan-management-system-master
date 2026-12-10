package ma.argancoop.modules.parametres.presentation.components;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import lombok.RequiredArgsConstructor;
import ma.argancoop.application.providers.LocaleProvider;
import org.springframework.stereotype.Component;

import java.util.Locale;

@Component
@RequiredArgsConstructor
public class LanguageSelectorComponent extends VBox {

    private final LocaleProvider localeProvider;

    private final ToggleGroup langGroup = new ToggleGroup();
    private final ToggleButton frenchBtn = new ToggleButton("Français");
    private final ToggleButton arabicBtn = new ToggleButton("العربية");
    private final ToggleButton englishBtn = new ToggleButton("English");

    public void init() {
        getStyleClass().add("language-selector");
        setSpacing(16);

        Label title = new Label("Langue");
        title.getStyleClass().add("section-title");

        Label description = new Label("Choisissez la langue de l'interface");
        description.getStyleClass().add("section-desc");

        styleToggle(frenchBtn);
        styleToggle(arabicBtn);
        styleToggle(englishBtn);

        frenchBtn.setToggleGroup(langGroup);
        arabicBtn.setToggleGroup(langGroup);
        englishBtn.setToggleGroup(langGroup);

        Locale current = localeProvider.getCurrentLocale();
        if ("ar".equals(current.getLanguage())) {
            arabicBtn.setSelected(true);
        } else if ("en".equals(current.getLanguage())) {
            englishBtn.setSelected(true);
        } else {
            frenchBtn.setSelected(true);
        }

        langGroup.selectedToggleProperty().addListener((obs, old, next) -> {
            if (next == frenchBtn) localeProvider.setLocale(Locale.FRENCH);
            else if (next == arabicBtn) localeProvider.setLocale(new Locale("ar"));
            else if (next == englishBtn) localeProvider.setLocale(Locale.ENGLISH);
        });

        HBox buttons = new HBox(12);
        buttons.setAlignment(Pos.CENTER_LEFT);
        buttons.getChildren().addAll(frenchBtn, arabicBtn, englishBtn);

        getChildren().addAll(title, description, buttons);
        setPadding(new Insets(20));
    }

    private void styleToggle(ToggleButton btn) {
        btn.getStyleClass().add("btn-lang-sm");
        btn.selectedProperty().addListener((obs, wasSelected, isSelected) -> {
            if (isSelected) {
                btn.getStyleClass().add("btn-lang-active");
            } else {
                btn.getStyleClass().remove("btn-lang-active");
            }
        });
        if (btn.isSelected()) {
            btn.getStyleClass().add("btn-lang-active");
        }
    }
}
