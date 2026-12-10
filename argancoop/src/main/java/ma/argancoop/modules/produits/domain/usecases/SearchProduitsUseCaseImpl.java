package ma.argancoop.modules.produits.domain.usecases;

import ma.argancoop.modules.produits.domain.entities.Produit;
import ma.argancoop.modules.produits.domain.repositories.ProduitRepository;
import org.springframework.stereotype.Service;
import java.util.List;

/**
 * Implementation of SearchProduitsUseCase.
 */
@Service
public class SearchProduitsUseCaseImpl implements SearchProduitsUseCase {

    private final ProduitRepository produitRepository;

    public SearchProduitsUseCaseImpl(ProduitRepository produitRepository) {
        this.produitRepository = produitRepository;
    }

    @Override
    public List<Produit> execute(String query) {
        return List.of();
    }
}
