package ma.argancoop.modules.produits.domain.usecases;

import ma.argancoop.modules.produits.domain.entities.MouvementStock;

/**
 * Use case interface for adjusting stock levels.
 */
public interface AdjustStockUseCase {
    MouvementStock execute(MouvementStock mouvement);
}
