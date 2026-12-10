package ma.argancoop.modules.produits.domain.usecases;

import ma.argancoop.modules.produits.domain.entities.Produit;
import java.util.List;

/**
 * Use case interface for retrieving all products.
 */
public interface GetAllProduitsUseCase {
    List<Produit> execute();
}
