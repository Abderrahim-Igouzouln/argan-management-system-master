package ma.argancoop.modules.notifications.domain.usecases;

import ma.argancoop.modules.notifications.domain.repositories.NotificationRepository;
import org.springframework.stereotype.Service;

/**
 * Implementation of MarkReadUseCase.
 */
@Service
public class MarkReadUseCaseImpl implements MarkReadUseCase {

    private final NotificationRepository notificationRepository;

    public MarkReadUseCaseImpl(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    @Override
    public void execute(Long notificationId) {
    }
}
