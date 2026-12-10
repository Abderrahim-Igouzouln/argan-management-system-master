package ma.argancoop.modules.emballages.domain.usecases;

import ma.argancoop.modules.emballages.domain.entities.AchatEmballage;

/**
 * Use case interface for recording a packaging purchase.
 */
public interface EnregistrerAchatEmballageUseCase {
    AchatEmballage execute(AchatEmballage achat);
}
