package ma.argancoop.modules.produits.data.datasources;

import ma.argancoop.modules.produits.data.entities.ProduitJpaEntity;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

/**
 * Local data source for product data.
 */
@Repository
public class ProduitLocalDataSource {

    public ProduitJpaEntity save(ProduitJpaEntity entity) {
        return null;
    }

    public Optional<ProduitJpaEntity> findById(Long id) {
        return Optional.empty();
    }

    public List<ProduitJpaEntity> findAll() {
        return List.of();
    }

    public void deleteById(Long id) {
    }
}
