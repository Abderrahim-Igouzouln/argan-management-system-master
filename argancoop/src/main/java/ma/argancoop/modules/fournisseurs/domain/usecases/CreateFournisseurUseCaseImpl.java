package ma.argancoop.modules.fournisseurs.domain.usecases;

import ma.argancoop.modules.fournisseurs.domain.entities.Fournisseur;
import ma.argancoop.modules.fournisseurs.domain.repositories.FournisseurRepository;
import org.springframework.stereotype.Service;

/**
 * Implementation of CreateFournisseurUseCase.
 */
@Service
public class CreateFournisseurUseCaseImpl implements CreateFournisseurUseCase {

    private final FournisseurRepository fournisseurRepository;

    public CreateFournisseurUseCaseImpl(FournisseurRepository fournisseurRepository) {
        this.fournisseurRepository = fournisseurRepository;
    }

    @Override
    public Fournisseur execute(Fournisseur fournisseur) {
        return fournisseurRepository.save(fournisseur);
    }
}
