package ma.argancoop.modules.parametres.data.mappers;

import ma.argancoop.modules.parametres.data.models.SettingsDTO;
import ma.argancoop.modules.parametres.domain.entities.AppSettings;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface SettingsMapper {

    AppSettings toDomain(SettingsDTO dto);

    SettingsDTO toDto(AppSettings settings);
}
