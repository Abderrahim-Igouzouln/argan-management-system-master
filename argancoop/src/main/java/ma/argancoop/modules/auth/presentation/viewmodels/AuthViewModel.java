package ma.argancoop.modules.auth.presentation.viewmodels;

import javafx.beans.property.*;

public class AuthViewModel {

    private final SimpleStringProperty username = new SimpleStringProperty("");
    private final SimpleStringProperty password = new SimpleStringProperty("");
    private final SimpleBooleanProperty loggedIn = new SimpleBooleanProperty(false);
    private final SimpleStringProperty errorMessage = new SimpleStringProperty("");

    public boolean login() {
        String user = username.get();
        String pass = password.get();

        if (user == null || user.isBlank() || pass == null || pass.isBlank()) {
            errorMessage.set("Veuillez remplir tous les champs");
            return false;
        }

        loggedIn.set(true);
        errorMessage.set("");
        return true;
    }

    public void logout() {
        username.set("");
        password.set("");
        loggedIn.set(false);
        errorMessage.set("");
    }

    public SimpleStringProperty usernameProperty() { return username; }
    public SimpleStringProperty passwordProperty() { return password; }
    public SimpleBooleanProperty loggedInProperty() { return loggedIn; }
    public SimpleStringProperty errorMessageProperty() { return errorMessage; }
}
