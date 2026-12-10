package ma.argancoop.modules.matieres.domain.usecases;

import ma.argancoop.modules.matieres.domain.entities.MatierePremiere;
import ma.argancoop.modules.matieres.domain.repositories.MatiereRepository;
import org.springframework.stereotype.Service;
import java.util.List;

/**
 * Implementation of GetAllMatieresUseCase.
 */
@Service
public class GetAllMatieresUseCaseImpl implements GetAllMatieresUseCase {

    private final MatiereRepository matiereRepository;

    public GetAllMatieresUseCaseImpl(MatiereRepository matiereRepository) {
        this.matiereRepository = matiereRepository;
    }

    @Override
    public List<MatierePremiere> execute() {
        return matiereRepository.findAll();
    }
}
