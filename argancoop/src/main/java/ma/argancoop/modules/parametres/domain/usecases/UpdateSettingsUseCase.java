package ma.argancoop.modules.parametres.domain.usecases;

import ma.argancoop.modules.parametres.domain.entities.AppSettings;

/**
 * Use case interface for updating settings.
 */
public interface UpdateSettingsUseCase {
    AppSettings execute(AppSettings settings);
}
