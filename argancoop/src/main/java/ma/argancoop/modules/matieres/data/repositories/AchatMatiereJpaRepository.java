package ma.argancoop.modules.matieres.data.repositories;

import ma.argancoop.modules.matieres.data.entities.AchatMatiereJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface AchatMatiereJpaRepository extends JpaRepository<AchatMatiereJpaEntity, UUID> {
}
