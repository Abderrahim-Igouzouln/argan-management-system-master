package ma.argancoop.modules.parametres.domain.repositories;

import ma.argancoop.modules.parametres.domain.entities.AppSettings;
import java.util.Optional;

/**
 * Repository interface for settings data access.
 */
public interface SettingsRepository {
    Optional<AppSettings> find();
    AppSettings save(AppSettings settings);
}
