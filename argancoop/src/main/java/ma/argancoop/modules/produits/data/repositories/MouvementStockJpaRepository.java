package ma.argancoop.modules.produits.data.repositories;

import ma.argancoop.modules.produits.data.entities.MouvementStockJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface MouvementStockJpaRepository extends JpaRepository<MouvementStockJpaEntity, UUID> {
    List<MouvementStockJpaEntity> findByProduitIdOrderByCreatedAtDesc(UUID produitId);
}
