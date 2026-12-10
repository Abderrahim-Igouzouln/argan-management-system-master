package ma.argancoop.application.controllers;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.StackPane;
import lombok.RequiredArgsConstructor;
import ma.argancoop.application.navigation.NavigationManager;
import ma.argancoop.application.session.SessionManager;
import ma.argancoop.core.i18n.I18nService;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class LoginController {

    private final SessionManager sessionManager;
    private final NavigationManager navigationManager;
    private final I18nService i18nService;

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;
    @FXML private Label capsLockWarning;
    @FXML private Label attemptsLabel;
    @FXML private Button loginButton;
    @FXML private Button togglePassBtn;

    private boolean passwordVisible = false;
    private int loginAttempts = 0;
    private TextField visiblePasswordField;
    private boolean authenticating = false;

    @FXML
    public void initialize() {
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);
        capsLockWarning.setVisible(false);
        capsLockWarning.setManaged(false);
        attemptsLabel.setVisible(false);
        attemptsLabel.setManaged(false);

        visiblePasswordField = new TextField();
        visiblePasswordField.setPromptText("••••••••");
        visiblePasswordField.getStyleClass().add("login-field");
        visiblePasswordField.setVisible(false);
        visiblePasswordField.setManaged(false);
        passwordField.textProperty().bindBidirectional(visiblePasswordField.textProperty());

        StackPane passwordPane = (StackPane) passwordField.getParent();
        passwordPane.getChildren().add(visiblePasswordField);

        usernameField.setOnAction(e -> passwordField.requestFocus());

        passwordField.setOnKeyReleased(e -> detectCapsLock());
        usernameField.setOnKeyReleased(e -> detectCapsLock());
    }

    private void detectCapsLock() {
        try {
            boolean capsOn = java.awt.Toolkit.getDefaultToolkit()
                .getLockingKeyState(java.awt.event.KeyEvent.VK_CAPS_LOCK);
            capsLockWarning.setVisible(capsOn);
            capsLockWarning.setManaged(capsOn);
        } catch (Exception ignored) {
            capsLockWarning.setVisible(false);
            capsLockWarning.setManaged(false);
        }
    }

    @FXML
    public void handleLogin() {
        if (authenticating) return;

        String username = usernameField.getText().trim();
        String rawPassword = passwordField.isVisible()
                ? passwordField.getText()
                : visiblePasswordField.getText();
        char[] password = rawPassword.toCharArray();

        if (username.isEmpty() || password.length == 0) {
            showError(i18nService.get("login.error.required"));
            return;
        }

        setAuthenticating(true);

        new Thread(() -> {
            String errorKey = sessionManager.authenticate(username, password);
            java.util.Arrays.fill(password, '\0');

            Platform.runLater(() -> {
                if (errorKey == null) {
                    sessionManager.navigateToDashboard();
                } else {
                    loginAttempts++;
                    showError(i18nService.get(errorKey));
                    if (loginAttempts >= 2 && loginAttempts < 5) {
                        attemptsLabel.setText(i18nService.get("login.attempts", String.valueOf(loginAttempts)));
                        attemptsLabel.setVisible(true);
                        attemptsLabel.setManaged(true);
                    }
                    if (loginAttempts >= 5) {
                        attemptsLabel.setText(i18nService.get("login.locked"));
                        attemptsLabel.setVisible(true);
                        attemptsLabel.setManaged(true);
                    }
                    setAuthenticating(false);
                }
            });
        }, "auth-thread").start();
    }

    private void setAuthenticating(boolean state) {
        this.authenticating = state;
        loginButton.setDisable(state || loginAttempts >= 5);
        loginButton.setText(state
                ? i18nService.get("login.connecting")
                : i18nService.get("login.submit"));
        usernameField.setDisable(state);
        passwordField.setDisable(state);
        visiblePasswordField.setDisable(state);
        togglePassBtn.setDisable(state);
    }

    @FXML
    public void handleTogglePassword() {
        passwordVisible = !passwordVisible;
        if (passwordVisible) {
            visiblePasswordField.setText(passwordField.getText());
            passwordField.setVisible(false);
            passwordField.setManaged(false);
            visiblePasswordField.setVisible(true);
            visiblePasswordField.setManaged(true);
            togglePassBtn.setText("\uD83D\uDE48");
        } else {
            passwordField.setText(visiblePasswordField.getText());
            visiblePasswordField.setVisible(false);
            visiblePasswordField.setManaged(false);
            passwordField.setVisible(true);
            passwordField.setManaged(true);
            togglePassBtn.setText("\uD83D\uDC41");
        }
    }

    @FXML
    public void switchFr() {
        i18nService.switchToFrench();
        navigationManager.reloadLoginView();
    }

    @FXML
    public void switchAr() {
        i18nService.switchToArabic();
        navigationManager.reloadLoginView();
    }

    @FXML
    public void handleForgotPassword() {
        Alert info = new Alert(Alert.AlertType.INFORMATION);
        info.setTitle(i18nService.get("login.forgot.title"));
        info.setHeaderText(i18nService.get("login.forgot.header"));
        info.setContentText(i18nService.get("login.forgot.content"));
        info.showAndWait();
    }

    private void showError(String msg) {
        errorLabel.setText("\u26a0 " + msg);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
        errorLabel.getStyleClass().remove("shake");
        Platform.runLater(() -> errorLabel.getStyleClass().add("shake"));
    }
}
