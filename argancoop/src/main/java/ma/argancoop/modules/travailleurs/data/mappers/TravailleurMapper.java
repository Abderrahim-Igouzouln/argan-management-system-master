package ma.argancoop.modules.travailleurs.data.mappers;

import ma.argancoop.modules.travailleurs.data.entities.TravailleurJpaEntity;
import ma.argancoop.modules.travailleurs.data.models.TravailleurDTO;
import ma.argancoop.modules.travailleurs.domain.entities.Travailleur;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface TravailleurMapper {

    Travailleur toDomain(TravailleurJpaEntity entity);

    TravailleurJpaEntity toJpa(Travailleur domain);

    TravailleurDTO toDto(Travailleur domain);
}
