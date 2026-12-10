package ma.argancoop.modules.emballages.domain.usecases;

import ma.argancoop.modules.emballages.domain.entities.Emballage;
import ma.argancoop.modules.emballages.domain.repositories.EmballageRepository;
import org.springframework.stereotype.Service;

/**
 * Implementation of CreateEmballageUseCase.
 */
@Service
public class CreateEmballageUseCaseImpl implements CreateEmballageUseCase {

    private final EmballageRepository emballageRepository;

    public CreateEmballageUseCaseImpl(EmballageRepository emballageRepository) {
        this.emballageRepository = emballageRepository;
    }

    @Override
    public Emballage execute(Emballage emballage) {
        return emballageRepository.save(emballage);
    }
}
