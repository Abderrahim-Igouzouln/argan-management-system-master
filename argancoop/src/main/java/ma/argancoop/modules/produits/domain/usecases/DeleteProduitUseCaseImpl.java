package ma.argancoop.modules.produits.domain.usecases;

import ma.argancoop.modules.produits.domain.repositories.ProduitRepository;
import org.springframework.stereotype.Service;

/**
 * Implementation of DeleteProduitUseCase.
 */
@Service
public class DeleteProduitUseCaseImpl implements DeleteProduitUseCase {

    private final ProduitRepository produitRepository;

    public DeleteProduitUseCaseImpl(ProduitRepository produitRepository) {
        this.produitRepository = produitRepository;
    }

    @Override
    public void execute(Long id) {
        produitRepository.deleteById(id);
    }
}
