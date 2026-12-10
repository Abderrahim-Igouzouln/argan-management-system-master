package ma.argancoop.modules.produits.domain.usecases;

import ma.argancoop.modules.produits.domain.entities.Produit;
import ma.argancoop.modules.produits.domain.repositories.ProduitRepository;
import org.springframework.stereotype.Service;

/**
 * Implementation of UpdateProduitUseCase.
 */
@Service
public class UpdateProduitUseCaseImpl implements UpdateProduitUseCase {

    private final ProduitRepository produitRepository;

    public UpdateProduitUseCaseImpl(ProduitRepository produitRepository) {
        this.produitRepository = produitRepository;
    }

    @Override
    public Produit execute(Produit produit) {
        return produitRepository.save(produit);
    }
}
