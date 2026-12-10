package ma.argancoop.modules.emballages.data.mappers;

import ma.argancoop.modules.emballages.data.entities.AchatEmballageJpaEntity;
import ma.argancoop.modules.emballages.data.models.AchatEmballageDTO;
import ma.argancoop.modules.emballages.domain.entities.AchatEmballage;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface AchatEmballageMapper {

    AchatEmballage toDomain(AchatEmballageJpaEntity entity);

    AchatEmballageJpaEntity toJpa(AchatEmballage domain);

    AchatEmballageDTO toDto(AchatEmballage domain);
}
