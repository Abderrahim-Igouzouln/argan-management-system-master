package ma.argancoop.modules.fournisseurs.data.repositories;

import ma.argancoop.modules.fournisseurs.data.entities.FournisseurJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface FournisseurJpaRepository extends JpaRepository<FournisseurJpaEntity, UUID> {
}
