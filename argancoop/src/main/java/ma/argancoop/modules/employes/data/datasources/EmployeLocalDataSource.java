package ma.argancoop.modules.employes.data.datasources;

import lombok.RequiredArgsConstructor;
import ma.argancoop.modules.employes.data.entities.EmployeJpaEntity;
import ma.argancoop.modules.employes.data.repositories.EmployeJpaRepository;
import ma.argancoop.modules.employes.domain.entities.Poste;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class EmployeLocalDataSource {

    private final EmployeJpaRepository jpaRepository;

    public EmployeJpaEntity save(EmployeJpaEntity entity) {
        return jpaRepository.save(entity);
    }

    public Optional<EmployeJpaEntity> findById(UUID id) {
        return jpaRepository.findById(id);
    }

    public List<EmployeJpaEntity> findAll() {
        return jpaRepository.findAll();
    }

    public List<EmployeJpaEntity> findByPoste(Poste poste) {
        return jpaRepository.findByPoste(poste);
    }

    public List<EmployeJpaEntity> findByActif(boolean actif) {
        return jpaRepository.findByActif(actif);
    }
}
