package ma.argancoop.shared.presentation.screens;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import org.springframework.stereotype.Component;

@Component
public class NotFoundScreen extends Pane {

    public NotFoundScreen() {
        VBox container = new VBox(10);
        container.setAlignment(Pos.CENTER);
        container.getStyleClass().add("empty-state");

        Label icon = new Label("404");
        icon.getStyleClass().add("empty-icon");
        icon.setStyle("-fx-font-size: 64px; -fx-font-weight: bold;");

        Label message = new Label("Page non trouv\u00E9e");
        message.getStyleClass().add("empty-text");
        message.setStyle("-fx-font-size: 20px;");

        Label hint = new Label("La page que vous cherchez n'existe pas ou a \u00E9t\u00E9 d\u00E9plac\u00E9e.");
        hint.getStyleClass().add("empty-text");

        container.getChildren().addAll(icon, message, hint);
        getChildren().add(container);
        getStyleClass().add("page-view");
    }
}
