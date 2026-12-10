package ma.argancoop.modules.parametres.domain.usecases;

import ma.argancoop.modules.parametres.domain.entities.AppSettings;
import ma.argancoop.modules.parametres.domain.repositories.SettingsRepository;
import org.springframework.stereotype.Service;

/**
 * Implementation of UpdateSettingsUseCase.
 */
@Service
public class UpdateSettingsUseCaseImpl implements UpdateSettingsUseCase {

    private final SettingsRepository settingsRepository;

    public UpdateSettingsUseCaseImpl(SettingsRepository settingsRepository) {
        this.settingsRepository = settingsRepository;
    }

    @Override
    public AppSettings execute(AppSettings settings) {
        return settingsRepository.save(settings);
    }
}
