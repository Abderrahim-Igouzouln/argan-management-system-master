package ma.argancoop.modules.auth.presentation.screens;

import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import ma.argancoop.modules.auth.presentation.components.LoginFormComponent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class LoginScreen extends VBox {

    private final LoginFormComponent loginForm;

    @Autowired
    public LoginScreen(LoginFormComponent loginForm) {
        this.loginForm = loginForm;
        initialize();
    }

    private void initialize() {
        getStyleClass().add("login-screen");

        Label logo = new Label("ArganCoop");
        logo.getStyleClass().add("logo");

        setAlignment(Pos.CENTER);
        setMaxWidth(400);
        setSpacing(20);

        getChildren().addAll(logo, loginForm);
    }
}
