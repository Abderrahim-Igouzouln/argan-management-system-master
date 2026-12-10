package ma.argancoop.modules.emballages.domain.usecases;

import ma.argancoop.modules.emballages.domain.entities.AchatEmballage;
import ma.argancoop.modules.emballages.domain.repositories.AchatEmballageRepository;
import org.springframework.stereotype.Service;

/**
 * Implementation of EnregistrerAchatEmballageUseCase.
 */
@Service
public class EnregistrerAchatEmballageUseCaseImpl implements EnregistrerAchatEmballageUseCase {

    private final AchatEmballageRepository achatEmballageRepository;

    public EnregistrerAchatEmballageUseCaseImpl(AchatEmballageRepository achatEmballageRepository) {
        this.achatEmballageRepository = achatEmballageRepository;
    }

    @Override
    public AchatEmballage execute(AchatEmballage achat) {
        return achatEmballageRepository.save(achat);
    }
}
