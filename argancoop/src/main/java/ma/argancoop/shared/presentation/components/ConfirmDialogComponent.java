package ma.argancoop.shared.presentation.components;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import org.springframework.stereotype.Component;

@Component
public class ConfirmDialogComponent extends VBox {

    private final Label titleLabel = new Label();
    private final Label messageLabel = new Label();
    private final Button confirmButton = new Button("Confirmer");
    private final Button cancelButton = new Button("Annuler");

    public ConfirmDialogComponent() {
        getStyleClass().add("confirm-dialog");
        setAlignment(Pos.CENTER);
        setSpacing(15);
        setPadding(new Insets(20));
        titleLabel.getStyleClass().add("dialog-title");
        messageLabel.getStyleClass().add("dialog-message");
        messageLabel.setWrapText(true);
        HBox buttonBar = new HBox(10, cancelButton, confirmButton);
        buttonBar.setAlignment(Pos.CENTER_RIGHT);
        confirmButton.getStyleClass().add("btn-primary");
        cancelButton.getStyleClass().add("btn-secondary");
        getChildren().addAll(titleLabel, messageLabel, buttonBar);
    }

    public void configure(String title, String message, Runnable onConfirm) {
        titleLabel.setText(title);
        messageLabel.setText(message);
        confirmButton.setOnAction(e -> onConfirm.run());
    }

    public Button getConfirmButton() {
        return confirmButton;
    }

    public Button getCancelButton() {
        return cancelButton;
    }
}
