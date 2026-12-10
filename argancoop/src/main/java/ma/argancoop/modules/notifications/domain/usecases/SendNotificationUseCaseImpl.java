package ma.argancoop.modules.notifications.domain.usecases;

import ma.argancoop.modules.notifications.domain.entities.Notification;
import ma.argancoop.modules.notifications.domain.repositories.NotificationRepository;
import org.springframework.stereotype.Service;

/**
 * Implementation of SendNotificationUseCase.
 */
@Service
public class SendNotificationUseCaseImpl implements SendNotificationUseCase {

    private final NotificationRepository notificationRepository;

    public SendNotificationUseCaseImpl(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    @Override
    public Notification execute(Notification notification) {
        return notificationRepository.save(notification);
    }
}
