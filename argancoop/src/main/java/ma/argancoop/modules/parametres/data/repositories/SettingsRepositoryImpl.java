package ma.argancoop.modules.parametres.data.repositories;

import ma.argancoop.modules.parametres.domain.entities.AppSettings;
import ma.argancoop.modules.parametres.domain.repositories.SettingsRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

/**
 * Implementation of SettingsRepository.
 */
@Repository
public class SettingsRepositoryImpl implements SettingsRepository {

    @Override
    public Optional<AppSettings> find() {
        return Optional.empty();
    }

    @Override
    public AppSettings save(AppSettings settings) {
        return null;
    }
}
