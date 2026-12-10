package ma.argancoop.modules.produits.domain.repositories;

import ma.argancoop.modules.produits.domain.entities.Produit;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for product data access.
 */
public interface ProduitRepository {
    Produit save(Produit produit);
    Optional<Produit> findById(Long id);
    List<Produit> findAll();
    void deleteById(Long id);
}
