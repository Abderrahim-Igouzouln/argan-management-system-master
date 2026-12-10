package ma.argancoop.modules.notifications.presentation.viewmodels;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import ma.argancoop.modules.notifications.domain.entities.Notification;
import ma.argancoop.modules.notifications.domain.repositories.NotificationRepository;

public class NotificationViewModel {

    private final NotificationRepository notificationRepository;
    private final ObservableList<Notification> notifications = FXCollections.observableArrayList();
    private final IntegerProperty countUnread = new SimpleIntegerProperty();

    public NotificationViewModel(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    public void loadNotifications() {
        var all = notificationRepository.findAll();
        notifications.setAll(all);
        countUnread.set((int) all.stream().filter(n -> !isRead(n)).count());
    }

    private boolean isRead(Notification notification) {
        return false;
    }

    public IntegerProperty countUnreadProperty() {
        return countUnread;
    }

    public ObservableList<Notification> notificationsProperty() {
        return notifications;
    }
}
