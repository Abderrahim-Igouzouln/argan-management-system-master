package ma.argancoop.modules.inventaire.data.repositories;

import ma.argancoop.modules.inventaire.data.entities.LigneInventaireJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface LigneInventaireJpaRepository extends JpaRepository<LigneInventaireJpaEntity, UUID> {
    List<LigneInventaireJpaEntity> findByInventaireId(UUID inventaireId);
    void deleteByInventaireId(UUID inventaireId);
}
