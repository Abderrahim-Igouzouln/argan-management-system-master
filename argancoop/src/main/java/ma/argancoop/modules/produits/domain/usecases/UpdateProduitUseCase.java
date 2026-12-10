package ma.argancoop.modules.produits.domain.usecases;

import ma.argancoop.modules.produits.domain.entities.Produit;

/**
 * Use case interface for updating a product.
 */
public interface UpdateProduitUseCase {
    Produit execute(Produit produit);
}
