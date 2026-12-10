package ma.argancoop.modules.emballages.domain.usecases;

import ma.argancoop.modules.emballages.domain.entities.Emballage;

/**
 * Use case interface for creating packaging.
 */
public interface CreateEmballageUseCase {
    Emballage execute(Emballage emballage);
}
