package ma.argancoop.modules.employes.data.repositories;

import ma.argancoop.modules.employes.data.entities.FichePaieJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface FichePaieJpaRepository extends JpaRepository<FichePaieJpaEntity, UUID> {
    List<FichePaieJpaEntity> findByEmployeId(UUID employeId);
    List<FichePaieJpaEntity> findByEmployeIdAndMoisAndAnnee(UUID employeId, int mois, int annee);
}
