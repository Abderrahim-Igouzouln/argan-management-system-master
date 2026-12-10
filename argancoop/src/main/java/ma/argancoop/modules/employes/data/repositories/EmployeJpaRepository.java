package ma.argancoop.modules.employes.data.repositories;

import ma.argancoop.modules.employes.data.entities.EmployeJpaEntity;
import ma.argancoop.modules.employes.domain.entities.Poste;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface EmployeJpaRepository extends JpaRepository<EmployeJpaEntity, UUID> {
    List<EmployeJpaEntity> findByPoste(Poste poste);
    List<EmployeJpaEntity> findByActif(boolean actif);
}
