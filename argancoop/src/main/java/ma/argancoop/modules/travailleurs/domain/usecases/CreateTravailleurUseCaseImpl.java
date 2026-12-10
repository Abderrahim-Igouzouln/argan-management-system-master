package ma.argancoop.modules.travailleurs.domain.usecases;

import ma.argancoop.modules.travailleurs.domain.entities.Travailleur;
import ma.argancoop.modules.travailleurs.domain.repositories.TravailleurRepository;
import org.springframework.stereotype.Service;

/**
 * Implementation of CreateTravailleurUseCase.
 */
@Service
public class CreateTravailleurUseCaseImpl implements CreateTravailleurUseCase {

    private final TravailleurRepository travailleurRepository;

    public CreateTravailleurUseCaseImpl(TravailleurRepository travailleurRepository) {
        this.travailleurRepository = travailleurRepository;
    }

    @Override
    public Travailleur execute(Travailleur travailleur) {
        return travailleurRepository.save(travailleur);
    }
}
