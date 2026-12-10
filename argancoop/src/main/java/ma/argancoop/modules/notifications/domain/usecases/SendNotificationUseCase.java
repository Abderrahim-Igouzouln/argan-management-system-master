package ma.argancoop.modules.notifications.domain.usecases;

import ma.argancoop.modules.notifications.domain.entities.Notification;

/**
 * Use case interface for sending a notification.
 */
public interface SendNotificationUseCase {
    Notification execute(Notification notification);
}
