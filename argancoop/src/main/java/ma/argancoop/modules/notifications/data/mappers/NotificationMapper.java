package ma.argancoop.modules.notifications.data.mappers;

import ma.argancoop.modules.notifications.data.entities.NotificationJpaEntity;
import ma.argancoop.modules.notifications.data.models.NotificationDTO;
import ma.argancoop.modules.notifications.domain.entities.Notification;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface NotificationMapper {

    Notification toDomain(NotificationJpaEntity entity);

    NotificationJpaEntity toJpa(Notification domain);

    NotificationDTO toDto(Notification domain);
}
