package ma.argancoop.shared.presentation.components;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import org.springframework.stereotype.Component;

@Component
public class ErrorDialogComponent extends VBox {

    private final Text iconText = new Text("\u26A0");
    private final Label titleLabel = new Label("Erreur");
    private final Label messageLabel = new Label();
    private final Button closeButton = new Button("Fermer");

    public ErrorDialogComponent() {
        getStyleClass().add("error-dialog");
        setAlignment(Pos.CENTER);
        setSpacing(12);
        setPadding(new Insets(20));
        iconText.setStyle("-fx-fill: #E74C3C; -fx-font-size: 36px;");
        titleLabel.getStyleClass().add("error-title");
        messageLabel.getStyleClass().add("error-message");
        messageLabel.setWrapText(true);
        closeButton.getStyleClass().add("btn-danger");
        closeButton.setOnAction(e -> setVisible(false));
        getChildren().addAll(iconText, titleLabel, messageLabel, closeButton);
    }

    public void showError(String title, String message) {
        titleLabel.setText(title);
        messageLabel.setText(message);
        setVisible(true);
    }
}
