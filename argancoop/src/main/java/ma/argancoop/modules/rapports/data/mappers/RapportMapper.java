package ma.argancoop.modules.rapports.data.mappers;

import ma.argancoop.modules.rapports.data.models.RapportDTO;
import ma.argancoop.modules.rapports.domain.entities.Rapport;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface RapportMapper {

    RapportDTO toDto(Rapport domain);
}
