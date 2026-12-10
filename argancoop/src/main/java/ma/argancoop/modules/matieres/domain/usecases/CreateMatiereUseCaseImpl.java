package ma.argancoop.modules.matieres.domain.usecases;

import ma.argancoop.modules.matieres.domain.entities.MatierePremiere;
import ma.argancoop.modules.matieres.domain.repositories.MatiereRepository;
import org.springframework.stereotype.Service;

/**
 * Implementation of CreateMatiereUseCase.
 */
@Service
public class CreateMatiereUseCaseImpl implements CreateMatiereUseCase {

    private final MatiereRepository matiereRepository;

    public CreateMatiereUseCaseImpl(MatiereRepository matiereRepository) {
        this.matiereRepository = matiereRepository;
    }

    @Override
    public MatierePremiere execute(MatierePremiere matiere) {
        return matiereRepository.save(matiere);
    }
}
