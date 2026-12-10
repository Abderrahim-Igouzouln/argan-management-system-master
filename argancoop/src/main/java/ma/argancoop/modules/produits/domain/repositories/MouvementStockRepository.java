package ma.argancoop.modules.produits.domain.repositories;

import ma.argancoop.modules.produits.domain.entities.MouvementStock;
import java.util.List;

/**
 * Repository interface for stock movement data access.
 */
public interface MouvementStockRepository {
    MouvementStock save(MouvementStock mouvement);
    List<MouvementStock> findByProduitId(Long produitId);
}
