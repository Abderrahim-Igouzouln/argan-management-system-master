package ma.argancoop.modules.notifications.presentation.components;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.springframework.stereotype.Component;

@Component
public class NotificationBadgeComponent extends VBox {

    private final Label countLabel = new Label("0");

    public NotificationBadgeComponent() {
        getStyleClass().add("notification-badge");

        StackPane badgeContainer = new StackPane();
        badgeContainer.setAlignment(Pos.TOP_RIGHT);
        badgeContainer.getStyleClass().add("badge-container");

        countLabel.getStyleClass().add("badge-count");
        countLabel.setVisible(false);
        getChildren().add(badgeContainer);
    }

    public void setCount(int count) {
        if (count > 0) {
            countLabel.setText(count > 99 ? "99+" : String.valueOf(count));
            countLabel.setVisible(true);
        } else {
            countLabel.setVisible(false);
        }
    }

    public int getCount() {
        String text = countLabel.getText();
        if (text.isEmpty() || "0".equals(text)) return 0;
        if ("99+".equals(text)) return 100;
        return Integer.parseInt(text);
    }
}
