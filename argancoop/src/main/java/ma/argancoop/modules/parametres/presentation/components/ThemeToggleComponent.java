package ma.argancoop.modules.parametres.presentation.components;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import lombok.RequiredArgsConstructor;
import ma.argancoop.application.providers.ThemeProvider;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ThemeToggleComponent extends VBox {

    private final ThemeProvider themeProvider;

    private final Button toggleButton = new Button();
    private final Label statusLabel = new Label();

    public void init() {
        getStyleClass().add("theme-toggle");
        setSpacing(12);
        setPadding(new Insets(20));

        Label title = new Label("Th\u00E8me");
        title.getStyleClass().add("section-title");

        updateUI();

        toggleButton.getStyleClass().add("theme-toggle-btn");
        toggleButton.setOnAction(e -> {
            themeProvider.toggleTheme();
            updateUI();
        });

        HBox row = new HBox(15);
        row.setAlignment(Pos.CENTER_LEFT);
        Text icon = new Text();
        icon.textProperty().bind(toggleButton.textProperty());
        icon.getStyleClass().add("theme-icon");
        row.getChildren().addAll(toggleButton, statusLabel);

        getChildren().addAll(title, row);
    }

    private void updateUI() {
        boolean dark = themeProvider.isDark();
        toggleButton.setText(dark ? "\uD83C\uDF19" : "\u2600\uFE0F");
        statusLabel.setText(dark ? "Mode Sombre" : "Mode Clair");
    }
}
