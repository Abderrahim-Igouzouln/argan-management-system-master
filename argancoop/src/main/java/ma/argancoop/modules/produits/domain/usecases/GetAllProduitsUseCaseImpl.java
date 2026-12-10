package ma.argancoop.modules.produits.domain.usecases;

import ma.argancoop.modules.produits.domain.entities.Produit;
import ma.argancoop.modules.produits.domain.repositories.ProduitRepository;
import org.springframework.stereotype.Service;
import java.util.List;

/**
 * Implementation of GetAllProduitsUseCase.
 */
@Service
public class GetAllProduitsUseCaseImpl implements GetAllProduitsUseCase {

    private final ProduitRepository produitRepository;

    public GetAllProduitsUseCaseImpl(ProduitRepository produitRepository) {
        this.produitRepository = produitRepository;
    }

    @Override
    public List<Produit> execute() {
        return produitRepository.findAll();
    }
}
