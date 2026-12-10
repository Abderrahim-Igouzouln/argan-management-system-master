package ma.argancoop.shared.presentation.components;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.layout.VBox;
import org.springframework.stereotype.Component;

@Component
public class LoadingOverlayComponent extends VBox {

    private final ProgressIndicator spinner = new ProgressIndicator();
    private final Label messageLabel = new Label("Chargement...");

    public LoadingOverlayComponent() {
        getStyleClass().add("loading-overlay");
        setAlignment(Pos.CENTER);
        setSpacing(15);
        setPickOnBounds(false);
        setMouseTransparent(false);
        spinner.getStyleClass().add("loading-spinner");
        messageLabel.getStyleClass().add("loading-message");
        getChildren().addAll(spinner, messageLabel);
    }

    public void setMessage(String message) {
        messageLabel.setText(message);
    }

    public void start() {
        setVisible(true);
        setManaged(true);
    }

    public void stop() {
        setVisible(false);
        setManaged(false);
    }
}
