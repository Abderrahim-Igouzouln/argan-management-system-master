package ma.argancoop.modules.travailleurs.data.mappers;

import ma.argancoop.modules.travailleurs.data.entities.PaiementTravailleurJpaEntity;
import ma.argancoop.modules.travailleurs.domain.entities.PaiementTravailleur;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface PaiementTravailleurMapper {

    PaiementTravailleur toDomain(PaiementTravailleurJpaEntity entity);

    PaiementTravailleurJpaEntity toJpa(PaiementTravailleur domain);
}
