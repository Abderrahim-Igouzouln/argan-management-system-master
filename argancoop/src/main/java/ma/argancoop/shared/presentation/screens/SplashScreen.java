package ma.argancoop.shared.presentation.screens;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import org.springframework.stereotype.Component;

@Component
public class SplashScreen extends Pane {

    public SplashScreen() {
        VBox container = new VBox(15);
        container.setAlignment(Pos.CENTER);
        container.getStyleClass().add("login-root");

        Label title = new Label("Argan\u00B7Coop");
        title.getStyleClass().add("login-title");
        title.setStyle("-fx-font-size: 42px;");

        Label subtitle = new Label("Application de Gestion de la Coop\u00E9rative");
        subtitle.getStyleClass().add("login-subtitle");
        subtitle.setStyle("-fx-font-size: 16px;");

        ProgressIndicator spinner = new ProgressIndicator();
        spinner.setPrefSize(40, 40);
        spinner.setStyle("-fx-accent: #C9953C;");

        Label loading = new Label("Chargement en cours...");
        loading.setStyle("-fx-text-fill: #8B7355; -fx-font-size: 13px;");

        container.getChildren().addAll(title, subtitle, spinner, loading);
        getChildren().add(container);
    }
}
