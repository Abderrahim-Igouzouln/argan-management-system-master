package ma.argancoop.modules.produits.domain.usecases;

import ma.argancoop.modules.produits.domain.entities.Produit;

/**
 * Use case interface for creating a product.
 */
public interface CreateProduitUseCase {
    Produit execute(Produit produit);
}
