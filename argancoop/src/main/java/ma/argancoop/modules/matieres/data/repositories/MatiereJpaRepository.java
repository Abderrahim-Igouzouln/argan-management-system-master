package ma.argancoop.modules.matieres.data.repositories;

import ma.argancoop.modules.matieres.data.entities.MatiereJpaEntity;
import ma.argancoop.modules.matieres.domain.entities.TypeMatiere;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface MatiereJpaRepository extends JpaRepository<MatiereJpaEntity, UUID> {
    List<MatiereJpaEntity> findByTypeMatiere(TypeMatiere typeMatiere);
}
