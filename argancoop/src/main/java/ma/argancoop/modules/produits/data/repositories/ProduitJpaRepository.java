package ma.argancoop.modules.produits.data.repositories;

import ma.argancoop.modules.produits.data.entities.ProduitJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ProduitJpaRepository extends JpaRepository<ProduitJpaEntity, UUID> {
    List<ProduitJpaEntity> findByReference(String reference);
    List<ProduitJpaEntity> findByCategorie(String categorie);
    List<ProduitJpaEntity> findByStockActuelLessThan(int stockActuel);
    List<ProduitJpaEntity> findByActifTrue();
}
