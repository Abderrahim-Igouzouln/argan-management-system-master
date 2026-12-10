package ma.argancoop.modules.produits.domain.usecases;

import ma.argancoop.modules.produits.domain.entities.Produit;
import ma.argancoop.modules.produits.domain.repositories.ProduitRepository;
import org.springframework.stereotype.Service;

/**
 * Implementation of CreateProduitUseCase.
 */
@Service
public class CreateProduitUseCaseImpl implements CreateProduitUseCase {

    private final ProduitRepository produitRepository;

    public CreateProduitUseCaseImpl(ProduitRepository produitRepository) {
        this.produitRepository = produitRepository;
    }

    @Override
    public Produit execute(Produit produit) {
        return produitRepository.save(produit);
    }
}
