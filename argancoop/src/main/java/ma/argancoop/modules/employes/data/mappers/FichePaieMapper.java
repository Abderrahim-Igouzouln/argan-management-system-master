package ma.argancoop.modules.employes.data.mappers;

import ma.argancoop.modules.employes.data.entities.FichePaieJpaEntity;
import ma.argancoop.modules.employes.data.models.FichePaieDTO;
import ma.argancoop.modules.employes.domain.entities.FichePaie;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface FichePaieMapper {

    FichePaie toDomain(FichePaieJpaEntity entity);

    FichePaieJpaEntity toJpa(FichePaie domain);

    FichePaieDTO toDto(FichePaie domain);
}
