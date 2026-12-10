package ma.argancoop.modules.parametres.presentation.screens;

import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.control.ToggleButton;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import ma.argancoop.modules.parametres.presentation.components.CooperativeInfoComponent;
import ma.argancoop.modules.parametres.presentation.components.DatabaseBackupComponent;
import ma.argancoop.modules.parametres.presentation.components.LanguageSelectorComponent;
import ma.argancoop.modules.parametres.presentation.components.ThemeToggleComponent;
import org.springframework.stereotype.Component;

@Component
public class SettingsScreen extends VBox {

    private final CooperativeInfoComponent cooperativeInfo;
    private final LanguageSelectorComponent languageSelector;
    private final ThemeToggleComponent themeToggle;
    private final DatabaseBackupComponent databaseBackup;

    public SettingsScreen(CooperativeInfoComponent cooperativeInfo,
                          LanguageSelectorComponent languageSelector,
                          ThemeToggleComponent themeToggle,
                          DatabaseBackupComponent databaseBackup) {
        this.cooperativeInfo = cooperativeInfo;
        this.languageSelector = languageSelector;
        this.themeToggle = themeToggle;
        this.databaseBackup = databaseBackup;
        init();
    }

    private void init() {
        getStyleClass().add("page-view");
        setSpacing(15);

        Label header = new Label("Param\u00E8tres");
        header.getStyleClass().add("page-view-title");

        VBox infoSection = new VBox(10);
        infoSection.getStyleClass().add("settings-section");
        Label infoTitle = new Label("Informations de la Coop\u00E9rative");
        infoTitle.getStyleClass().add("settings-section-title");
        infoSection.getChildren().addAll(infoTitle, cooperativeInfo);

        VBox prefSection = new VBox(10);
        prefSection.getStyleClass().add("settings-section");
        Label prefTitle = new Label("Pr\u00E9f\u00E9rences");
        prefTitle.getStyleClass().add("settings-section-title");

        HBox langRow = new HBox(10);
        langRow.getChildren().addAll(new Label("Langue:"), languageSelector);
        HBox themeRow = new HBox(10);
        themeRow.getChildren().addAll(new Label("Th\u00E8me:"), themeToggle);
        prefSection.getChildren().addAll(prefTitle, langRow, themeRow);

        VBox backupSection = new VBox(10);
        backupSection.getStyleClass().add("settings-section");
        Label backupTitle = new Label("Sauvegarde");
        backupTitle.getStyleClass().add("settings-section-title");
        backupSection.getChildren().addAll(backupTitle, databaseBackup);

        HBox statusBar = new HBox();
        statusBar.getStyleClass().add("status-bar");
        Label statusLabel = new Label("Param\u00E8tres de l'application");
        statusLabel.getStyleClass().add("status-label");
        statusBar.getChildren().add(statusLabel);

        getChildren().addAll(header, infoSection, prefSection, backupSection, statusBar);
        setPadding(new Insets(20));
    }
}
