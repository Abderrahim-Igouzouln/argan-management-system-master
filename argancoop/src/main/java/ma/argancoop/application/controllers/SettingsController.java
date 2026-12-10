package ma.argancoop.application.controllers;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.Scene;
import javafx.stage.FileChooser;
import lombok.RequiredArgsConstructor;
import ma.argancoop.application.navigation.NavigationManager;
import ma.argancoop.application.providers.ThemeProvider;
import ma.argancoop.application.session.UserSession;
import ma.argancoop.core.i18n.I18nService;
import ma.argancoop.core.security.PasswordHasher;
import ma.argancoop.core.storage.PreferencesStorage;
import ma.argancoop.modules.auth.data.entities.UserJpaEntity;
import ma.argancoop.modules.auth.data.repositories.UserJpaRepository;
import org.springframework.stereotype.Component;

import java.io.File;

@Component
@RequiredArgsConstructor
public class SettingsController {

    private final NavigationManager navigationManager;
    private final I18nService i18n;
    private final ThemeProvider themeProvider;
    private final UserSession userSession;
    private final PasswordHasher passwordHasher;
    private final PreferencesStorage prefs;
    private final UserJpaRepository userRepository;

    @FXML private TextField coopNameField;
    @FXML private TextField coopAddressField;
    @FXML private TextField coopPhoneField;
    @FXML private TextField coopEmailField;
    @FXML private TextField coopCityField;
    @FXML private TextField coopIceField;
    @FXML private ComboBox<String> currencyCombo;
    @FXML private TextField defaultTvaField;
    @FXML private RadioButton themeLightBtn;
    @FXML private RadioButton themeDarkBtn;
    @FXML private PasswordField oldPasswordField;
    @FXML private PasswordField newPasswordField;
    @FXML private PasswordField confirmPasswordField;
    @FXML private TextField backupPathField;
    @FXML private Label backupStatusLabel;

    @FXML
    public void initialize() {
        // Prefill from storage/defaults
        if (currencyCombo != null) {
            currencyCombo.setItems(FXCollections.observableArrayList("MAD — Dirham marocain", "EUR — Euro", "USD — Dollar US"));
            currencyCombo.getSelectionModel().selectFirst();
        }
        if (defaultTvaField != null) defaultTvaField.setText("20");
        if (themeLightBtn != null) themeLightBtn.setSelected(true);
    }

    @FXML public void handleThemeLight() {
        Scene scene = navigationManager.getPrimaryStage().getScene();
        if (scene != null) {
            scene.getStylesheets().removeIf(s -> s.contains("dark-theme"));
        }
    }

    @FXML public void handleThemeDark() {
        Scene scene = navigationManager.getPrimaryStage().getScene();
        if (scene != null) {
            String darkCss = getClass().getResource("/styles/dark-theme.css").toExternalForm();
            if (!scene.getStylesheets().contains(darkCss)) {
                scene.getStylesheets().add(darkCss);
            }
        }
    }

    @FXML public void handleLangFr() {
        i18n.switchToFrench();
        navigationManager.applyLocale();
    }

    @FXML public void handleLangAr() {
        i18n.switchToArabic();
        navigationManager.applyLocale();
    }

    @FXML public void handleSave() {
        try {
            prefs.put("coop.name", coopNameField.getText().trim());
            prefs.put("coop.address", coopAddressField.getText().trim());
            prefs.put("coop.phone", coopPhoneField.getText().trim());
            prefs.put("coop.email", coopEmailField.getText().trim());
            prefs.put("coop.city", coopCityField.getText().trim());
            prefs.put("coop.ice", coopIceField.getText().trim());
            prefs.put("currency", currencyCombo.getValue() != null ? currencyCombo.getValue() : "MAD");
            prefs.put("tva.default", defaultTvaField.getText().isBlank() ? "20" : defaultTvaField.getText().trim());
            info("Paramètres enregistrés ✅", "Vos paramètres ont été sauvegardés avec succès.");
        } catch (Exception e) {
            error("Erreur", "Impossible d'enregistrer : " + e.getMessage());
        }
    }

    @FXML public void handleReset() {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Réinitialiser tous les paramètres aux valeurs par défaut ?",
                ButtonType.YES, ButtonType.CANCEL);
        confirm.setTitle("Réinitialisation");
        confirm.setHeaderText(null);
        confirm.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.YES) initialize();
        });
    }

    @FXML public void handleChangePassword() {
        String oldPw = oldPasswordField != null ? oldPasswordField.getText() : "";
        String newPw = newPasswordField != null ? newPasswordField.getText() : "";
        String confPw = confirmPasswordField != null ? confirmPasswordField.getText() : "";

        if (oldPw.isBlank() || newPw.isBlank()) { warn("Validation", "Remplissez tous les champs."); return; }
        if (!newPw.equals(confPw))               { warn("Validation", "Les nouveaux mots de passe ne correspondent pas."); return; }
        if (newPw.length() < 8)                  { warn("Validation", "Le mot de passe doit contenir au moins 8 caractères."); return; }

        try {
            UserJpaEntity user = userRepository.findById(userSession.getUserId()).orElse(null);
            if (user == null) { warn("Erreur", "Utilisateur introuvable."); return; }
            if (!passwordHasher.verify(oldPw.toCharArray(), user.getPasswordHash())) {
                warn("Erreur", "L'ancien mot de passe est incorrect."); return;
            }
            user.setPasswordHash(passwordHasher.hash(newPw.toCharArray()));
            userRepository.save(user);
            info("Succès ✅", "Mot de passe modifié avec succès.");
            if (oldPasswordField != null)     oldPasswordField.clear();
            if (newPasswordField != null)     newPasswordField.clear();
            if (confirmPasswordField != null) confirmPasswordField.clear();
        } catch (Exception e) {
            error("Erreur", "Échec du changement : " + e.getMessage());
        }
    }

    @FXML public void handleEnable2FA() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Authentification à deux facteurs");
        alert.setHeaderText("2FA — Google Authenticator");
        alert.setContentText("La configuration 2FA sera disponible prochainement.\n" +
            "Scannez le QR code avec Google Authenticator.");
        alert.showAndWait();
    }

    @FXML public void handleBrowseBackupPath() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Choisir le dossier de sauvegarde");
        File file = fc.showSaveDialog(navigationManager.getPrimaryStage());
        if (file != null && backupPathField != null) {
            backupPathField.setText(file.getAbsolutePath());
        }
    }

    @FXML public void handleBackupNow() {
        try {
            if (backupStatusLabel != null) backupStatusLabel.setText("⏳ Sauvegarde en cours…");
            String backupDir = backupPathField != null && !backupPathField.getText().isBlank()
                ? backupPathField.getText().trim()
                : System.getProperty("user.home") + "/.argancoop/backups";
            new java.io.File(backupDir).mkdirs();
            String backupFile = backupDir + "/argancoop-" + java.time.LocalDate.now() + ".sql";
            String url = "jdbc:h2:file:" + System.getProperty("user.home") + "/.argancoop/data/cooperative";
            try (java.sql.Connection conn = java.sql.DriverManager.getConnection(url, "sa", "");
                 java.sql.Statement stmt = conn.createStatement()) {
                var rs = stmt.executeQuery("SCRIPT TO '" + backupFile.replace("\\", "\\\\") + "'");
                if (rs.next()) rs.getString(1);
            }
            if (backupStatusLabel != null)
                backupStatusLabel.setText("✅ Sauvegarde terminée — " + java.io.File.separator + backupFile);
        } catch (Exception e) {
            if (backupStatusLabel != null) backupStatusLabel.setText("❌ Échec : " + e.getMessage());
        }
    }

    @FXML public void handleRestoreBackup() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Restaurer depuis une sauvegarde");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Fichiers SQL (H2)", "*.sql"));
        File file = fc.showOpenDialog(navigationManager.getPrimaryStage());
        if (file == null) return;
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Restaurer depuis : " + file.getName() + " ?\nToutes les données actuelles seront perdues !",
                ButtonType.YES, ButtonType.CANCEL);
        confirm.setTitle("Restauration");
        confirm.setHeaderText("⚠️ Opération irréversible");
        confirm.showAndWait().ifPresent(btn -> {
            if (btn != ButtonType.YES) return;
            try {
                String url = "jdbc:h2:file:" + System.getProperty("user.home") + "/.argancoop/data/cooperative";
                try (java.sql.Connection conn = java.sql.DriverManager.getConnection(url, "sa", "");
                     java.sql.Statement stmt = conn.createStatement()) {
                    stmt.execute("DROP ALL OBJECTS");
                    stmt.execute("RUNSCRIPT FROM '" + file.getAbsolutePath().replace("\\", "\\\\") + "'");
                }
                info("Restauration ✅", "Données restaurées depuis " + file.getName());
            } catch (Exception e) {
                error("Erreur", "Échec de la restauration : " + e.getMessage());
            }
        });
    }

    private void info(String t, String m)  { Alert a = new Alert(Alert.AlertType.INFORMATION); a.setTitle(t); a.setHeaderText(null); a.setContentText(m); a.showAndWait(); }
    private void warn(String t, String m)  { Alert a = new Alert(Alert.AlertType.WARNING);     a.setTitle(t); a.setHeaderText(null); a.setContentText(m); a.showAndWait(); }
    private void error(String t, String m) { Alert a = new Alert(Alert.AlertType.ERROR);       a.setTitle(t); a.setHeaderText(null); a.setContentText(m); a.showAndWait(); }
}
