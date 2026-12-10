package ma.argancoop.modules.produits.data.repositories;

import ma.argancoop.modules.produits.domain.entities.MouvementStock;
import ma.argancoop.modules.produits.domain.repositories.MouvementStockRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

/**
 * Implementation of MouvementStockRepository.
 */
@Repository
public class MouvementStockRepositoryImpl implements MouvementStockRepository {

    @Override
    public MouvementStock save(MouvementStock mouvement) {
        return null;
    }

    @Override
    public List<MouvementStock> findByProduitId(Long produitId) {
        return List.of();
    }
}
