package ma.argancoop.modules.parametres.domain.usecases;

import ma.argancoop.modules.parametres.domain.entities.AppSettings;

/**
 * Use case interface for retrieving settings.
 */
public interface GetSettingsUseCase {
    AppSettings execute();
}
