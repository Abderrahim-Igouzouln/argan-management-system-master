package ma.argancoop.modules.auth.presentation.components;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import org.springframework.stereotype.Component;

@Component
public class LoginFormComponent extends VBox {

    private final TextField usernameField = new TextField();
    private final PasswordField passwordField = new PasswordField();
    private final Button loginButton = new Button("Se connecter");
    private final Label errorLabel = new Label();

    public LoginFormComponent() {
        initialize();
    }

    private void initialize() {
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        grid.add(new Label("Nom d'utilisateur"), 0, 0);
        grid.add(usernameField, 1, 0);
        grid.add(new Label("Mot de passe"), 0, 1);
        grid.add(passwordField, 1, 1);
        grid.add(loginButton, 1, 2);

        loginButton.getStyleClass().addAll("btn", "btn-primary", "btn-block");

        errorLabel.getStyleClass().add("error-label");
        errorLabel.setVisible(false);

        getChildren().addAll(grid, errorLabel);
    }

    public TextField getUsernameField() { return usernameField; }
    public PasswordField getPasswordField() { return passwordField; }
    public Button getLoginButton() { return loginButton; }
    public Label getErrorLabel() { return errorLabel; }
}
