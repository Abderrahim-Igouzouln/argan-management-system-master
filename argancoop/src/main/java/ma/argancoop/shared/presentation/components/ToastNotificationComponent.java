package ma.argancoop.shared.presentation.components;

import javafx.animation.PauseTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.util.Duration;
import org.springframework.stereotype.Component;

@Component
public class ToastNotificationComponent extends VBox {

    private final HBox toastContainer = new HBox();
    private final Text iconText = new Text();
    private final Label messageLabel = new Label();
    private final PauseTransition timer = new PauseTransition(Duration.seconds(4));

    public ToastNotificationComponent() {
        getStyleClass().add("toast-notification");
        setAlignment(Pos.TOP_CENTER);
        setPadding(new Insets(5));
        setMouseTransparent(true);

        toastContainer.setAlignment(Pos.CENTER_LEFT);
        toastContainer.setSpacing(10);
        toastContainer.setPadding(new Insets(12, 20, 12, 20));
        toastContainer.getStyleClass().add("toast-container");

        messageLabel.getStyleClass().add("toast-message");
        messageLabel.setWrapText(true);

        toastContainer.getChildren().addAll(iconText, messageLabel);
        getChildren().add(toastContainer);

        timer.setOnFinished(e -> hide());
    }

    public void showSuccess(String message) {
        show(message, "\u2705", "toast-success");
    }

    public void showError(String message) {
        show(message, "\u274C", "toast-error");
    }

    public void showInfo(String message) {
        show(message, "\u2139\uFE0F", "toast-info");
    }

    private void show(String message, String icon, String styleClass) {
        iconText.setText(icon);
        messageLabel.setText(message);
        toastContainer.getStyleClass().removeAll("toast-success", "toast-error", "toast-info");
        toastContainer.getStyleClass().add(styleClass);
        setVisible(true);
        setManaged(true);
        timer.playFromStart();
    }

    public void hide() {
        setVisible(false);
        setManaged(false);
    }
}
