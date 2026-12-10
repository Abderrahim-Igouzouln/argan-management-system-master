package ma.argancoop.modules.matieres.data.mappers;

import ma.argancoop.modules.matieres.data.entities.MatiereJpaEntity;
import ma.argancoop.modules.matieres.data.models.MatiereDTO;
import ma.argancoop.modules.matieres.domain.entities.MatierePremiere;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface MatiereMapper {

    MatierePremiere toDomain(MatiereJpaEntity entity);

    MatiereJpaEntity toJpa(MatierePremiere domain);

    MatiereDTO toDto(MatierePremiere domain);
}
