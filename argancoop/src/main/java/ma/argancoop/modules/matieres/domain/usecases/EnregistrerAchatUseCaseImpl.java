package ma.argancoop.modules.matieres.domain.usecases;

import ma.argancoop.modules.matieres.domain.entities.AchatMatiere;
import ma.argancoop.modules.matieres.domain.repositories.AchatMatiereRepository;
import org.springframework.stereotype.Service;

/**
 * Implementation of EnregistrerAchatUseCase.
 */
@Service
public class EnregistrerAchatUseCaseImpl implements EnregistrerAchatUseCase {

    private final AchatMatiereRepository achatMatiereRepository;

    public EnregistrerAchatUseCaseImpl(AchatMatiereRepository achatMatiereRepository) {
        this.achatMatiereRepository = achatMatiereRepository;
    }

    @Override
    public AchatMatiere execute(AchatMatiere achat) {
        return achatMatiereRepository.save(achat);
    }
}
