package ma.argancoop.modules.parametres.domain.usecases;

import ma.argancoop.modules.parametres.domain.entities.AppSettings;
import ma.argancoop.modules.parametres.domain.repositories.SettingsRepository;
import org.springframework.stereotype.Service;

/**
 * Implementation of GetSettingsUseCase.
 */
@Service
public class GetSettingsUseCaseImpl implements GetSettingsUseCase {

    private final SettingsRepository settingsRepository;

    public GetSettingsUseCaseImpl(SettingsRepository settingsRepository) {
        this.settingsRepository = settingsRepository;
    }

    @Override
    public AppSettings execute() {
        return settingsRepository.find().orElse(null);
    }
}
