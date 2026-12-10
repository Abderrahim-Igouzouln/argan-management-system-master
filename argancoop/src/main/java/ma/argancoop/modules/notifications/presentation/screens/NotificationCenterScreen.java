package ma.argancoop.modules.notifications.presentation.screens;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import ma.argancoop.modules.notifications.presentation.components.NotificationBadgeComponent;
import ma.argancoop.modules.notifications.presentation.components.NotificationItemComponent;
import org.springframework.stereotype.Component;

@Component
public class NotificationCenterScreen extends VBox {

    private final NotificationBadgeComponent badge;
    private final NotificationItemComponent notificationItem;

    public NotificationCenterScreen(NotificationBadgeComponent badge, NotificationItemComponent notificationItem) {
        this.badge = badge;
        this.notificationItem = notificationItem;
        init();
    }

    private void init() {
        getStyleClass().add("page-view");
        setSpacing(15);

        HBox headerRow = new HBox(10);
        headerRow.setAlignment(Pos.CENTER_LEFT);
        Label header = new Label("Centre de Notifications");
        header.getStyleClass().add("page-view-title");
        headerRow.getChildren().addAll(header, badge);

        HBox toolbar = new HBox(10);
        toolbar.setAlignment(Pos.CENTER_LEFT);
        toolbar.getStyleClass().add("action-bar");

        Button markAllReadBtn = new Button("Tout marquer comme lu");
        markAllReadBtn.getStyleClass().addAll("action-button", "primary");

        Button clearBtn = new Button("Effacer tout");
        clearBtn.getStyleClass().addAll("action-button", "danger");

        toolbar.getChildren().addAll(markAllReadBtn, clearBtn);

        ListView<String> notificationList = new ListView<>();
        notificationList.setPlaceholder(new Label("Aucune notification"));
        VBox.setVgrow(notificationList, Priority.ALWAYS);

        HBox statusBar = new HBox();
        statusBar.getStyleClass().add("status-bar");
        Label statusLabel = new Label("0 notification non lue");
        statusLabel.getStyleClass().add("status-label");
        statusBar.getChildren().add(statusLabel);

        getChildren().addAll(headerRow, toolbar, notificationItem, notificationList, statusBar);
        setPadding(new Insets(20));
    }
}
