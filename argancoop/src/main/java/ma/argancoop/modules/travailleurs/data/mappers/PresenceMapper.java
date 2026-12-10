package ma.argancoop.modules.travailleurs.data.mappers;

import ma.argancoop.modules.travailleurs.data.entities.PresenceJpaEntity;
import ma.argancoop.modules.travailleurs.data.models.PresenceDTO;
import ma.argancoop.modules.travailleurs.domain.entities.Presence;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface PresenceMapper {

    Presence toDomain(PresenceJpaEntity entity);

    PresenceJpaEntity toJpa(Presence domain);

    PresenceDTO toDto(Presence domain);
}
