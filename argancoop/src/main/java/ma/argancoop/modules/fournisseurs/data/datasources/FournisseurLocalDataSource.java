package ma.argancoop.modules.fournisseurs.data.datasources;

import ma.argancoop.modules.fournisseurs.data.entities.FournisseurJpaEntity;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

/**
 * Local data source for supplier data.
 */
@Repository
public class FournisseurLocalDataSource {

    public FournisseurJpaEntity save(FournisseurJpaEntity entity) {
        return null;
    }

    public Optional<FournisseurJpaEntity> findById(Long id) {
        return Optional.empty();
    }

    public List<FournisseurJpaEntity> findAll() {
        return List.of();
    }
}
