package ma.argancoop.modules.matieres.data.mappers;

import ma.argancoop.modules.matieres.data.entities.AchatMatiereJpaEntity;
import ma.argancoop.modules.matieres.data.models.AchatMatiereDTO;
import ma.argancoop.modules.matieres.domain.entities.AchatMatiere;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface AchatMatiereMapper {

    AchatMatiere toDomain(AchatMatiereJpaEntity entity);

    AchatMatiereJpaEntity toJpa(AchatMatiere domain);

    AchatMatiereDTO toDto(AchatMatiere domain);
}
