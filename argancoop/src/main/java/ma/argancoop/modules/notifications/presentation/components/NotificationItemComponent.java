package ma.argancoop.modules.notifications.presentation.components;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import org.springframework.stereotype.Component;

@Component
public class NotificationItemComponent extends VBox {

    private final Text iconText = new Text();
    private final Label titleLabel = new Label();
    private final Label messageLabel = new Label();
    private final Label timeLabel = new Label();

    public NotificationItemComponent() {
        getStyleClass().add("notification-item");
        setPadding(new Insets(10, 15, 10, 15));

        HBox header = new HBox(10);
        header.setAlignment(Pos.CENTER_LEFT);

        iconText.getStyleClass().add("notification-icon");
        titleLabel.getStyleClass().add("notification-title");
        timeLabel.getStyleClass().add("notification-time");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        header.getChildren().addAll(iconText, titleLabel, spacer, timeLabel);
        header.setMaxWidth(Double.MAX_VALUE);

        messageLabel.getStyleClass().add("notification-message");
        messageLabel.setWrapText(true);

        getChildren().addAll(header, messageLabel);
        setOnMouseClicked(e -> getStyleClass().add("read"));
    }

    public void configure(String icon, String title, String message, String time) {
        iconText.setText(icon);
        titleLabel.setText(title);
        messageLabel.setText(message);
        timeLabel.setText(time);
    }

    public void markAsRead() {
        getStyleClass().remove("unread");
        getStyleClass().add("read");
    }

    public void markAsUnread() {
        getStyleClass().remove("read");
        getStyleClass().add("unread");
    }
}
