package ma.argancoop.modules.notifications.domain.repositories;

import ma.argancoop.modules.notifications.domain.entities.Notification;
import java.util.List;

/**
 * Repository interface for notification data access.
 */
public interface NotificationRepository {
    Notification save(Notification notification);
    List<Notification> findAll();
    List<Notification> findUnread();
}
