package ma.argancoop.modules.emballages.data.mappers;

import ma.argancoop.modules.emballages.data.entities.EmballageJpaEntity;
import ma.argancoop.modules.emballages.data.models.EmballageDTO;
import ma.argancoop.modules.emballages.domain.entities.Emballage;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface EmballageMapper {

    Emballage toDomain(EmballageJpaEntity entity);

    EmballageJpaEntity toJpa(Emballage domain);

    EmballageDTO toDto(Emballage domain);
}
