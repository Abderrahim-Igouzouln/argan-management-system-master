package ma.argancoop.modules.inventaire.data.repositories;

import ma.argancoop.modules.inventaire.data.entities.InventaireJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface InventaireJpaRepository extends JpaRepository<InventaireJpaEntity, UUID> {
    List<InventaireJpaEntity> findByStatutOrderByDateDebutDesc(String statut);
    List<InventaireJpaEntity> findAllByOrderByDateDebutDesc();
}
