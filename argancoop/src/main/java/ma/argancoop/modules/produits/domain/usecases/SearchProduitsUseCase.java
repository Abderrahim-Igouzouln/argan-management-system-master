package ma.argancoop.modules.produits.domain.usecases;

import ma.argancoop.modules.produits.domain.entities.Produit;
import java.util.List;

/**
 * Use case interface for searching products.
 */
public interface SearchProduitsUseCase {
    List<Produit> execute(String query);
}
