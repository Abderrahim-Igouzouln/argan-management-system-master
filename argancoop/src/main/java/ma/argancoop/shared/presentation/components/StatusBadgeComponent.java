package ma.argancoop.shared.presentation.components;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import org.springframework.stereotype.Component;

@Component
public class StatusBadgeComponent extends VBox {

    private final Label badgeLabel = new Label();

    public StatusBadgeComponent() {
        getStyleClass().add("status-badge");
        setAlignment(Pos.CENTER);
        setMaxWidth(120);
        badgeLabel.getStyleClass().add("badge-label");
        getChildren().add(badgeLabel);
    }

    public void setStatus(String status) {
        badgeLabel.setText(status);
        badgeLabel.getStyleClass().removeAll("badge-success", "badge-warning", "badge-danger", "badge-info", "badge-secondary");
        switch (status.toLowerCase()) {
            case "actif", "active", "pay\u00E9", "pay\u00E9e", "confirm\u00E9", "valid\u00E9" ->
                    badgeLabel.getStyleClass().add("badge-success");
            case "en attente", "pending", "en_cours" ->
                    badgeLabel.getStyleClass().add("badge-warning");
            case "inactif", "inactive", "annul\u00E9", "annul\u00E9e", "rejet\u00E9" ->
                    badgeLabel.getStyleClass().add("badge-danger");
            case "en cours", "livr\u00E9" ->
                    badgeLabel.getStyleClass().add("badge-info");
            default -> badgeLabel.getStyleClass().add("badge-secondary");
        }
    }

    public void setText(String text) {
        badgeLabel.setText(text);
    }
}
