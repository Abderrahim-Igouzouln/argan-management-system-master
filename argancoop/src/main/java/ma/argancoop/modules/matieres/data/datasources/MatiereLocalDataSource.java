package ma.argancoop.modules.matieres.data.datasources;

import lombok.RequiredArgsConstructor;
import ma.argancoop.modules.matieres.data.entities.MatiereJpaEntity;
import ma.argancoop.modules.matieres.data.repositories.MatiereJpaRepository;
import ma.argancoop.modules.matieres.domain.entities.TypeMatiere;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class MatiereLocalDataSource {

    private final MatiereJpaRepository jpaRepository;

    public MatiereJpaEntity save(MatiereJpaEntity entity) {
        return jpaRepository.save(entity);
    }

    public Optional<MatiereJpaEntity> findById(UUID id) {
        return jpaRepository.findById(id);
    }

    public List<MatiereJpaEntity> findAll() {
        return jpaRepository.findAll();
    }

    public List<MatiereJpaEntity> findByTypeMatiere(TypeMatiere type) {
        return jpaRepository.findByTypeMatiere(type);
    }
}
