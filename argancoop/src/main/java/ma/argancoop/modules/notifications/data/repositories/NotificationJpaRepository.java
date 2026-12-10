package ma.argancoop.modules.notifications.data.repositories;

import ma.argancoop.modules.notifications.data.entities.NotificationJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface NotificationJpaRepository extends JpaRepository<NotificationJpaEntity, UUID> {
    List<NotificationJpaEntity> findByDestinataireIdOrderByCreatedAtDesc(UUID destinataireId);
    List<NotificationJpaEntity> findByLueFalse();
}
