package ma.argancoop.modules.notifications.data.repositories;

import ma.argancoop.modules.notifications.domain.entities.Notification;
import ma.argancoop.modules.notifications.domain.repositories.NotificationRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

/**
 * Implementation of NotificationRepository.
 */
@Repository
public class NotificationRepositoryImpl implements NotificationRepository {

    @Override
    public Notification save(Notification notification) {
        return null;
    }

    @Override
    public List<Notification> findAll() {
        return List.of();
    }

    @Override
    public List<Notification> findUnread() {
        return List.of();
    }
}
