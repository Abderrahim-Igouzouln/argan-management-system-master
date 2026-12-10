package ma.argancoop.modules.emballages.data.datasources;

import lombok.RequiredArgsConstructor;
import ma.argancoop.modules.emballages.data.entities.EmballageJpaEntity;
import ma.argancoop.modules.emballages.data.repositories.EmballageJpaRepository;
import ma.argancoop.modules.emballages.domain.entities.TypeEmballage;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class EmballageLocalDataSource {

    private final EmballageJpaRepository jpaRepository;

    public EmballageJpaEntity save(EmballageJpaEntity entity) {
        return jpaRepository.save(entity);
    }

    public Optional<EmballageJpaEntity> findById(UUID id) {
        return jpaRepository.findById(id);
    }

    public List<EmballageJpaEntity> findAll() {
        return jpaRepository.findAll();
    }

    public List<EmballageJpaEntity> findByTypeEmballage(TypeEmballage type) {
        return jpaRepository.findByTypeEmballage(type);
    }
}
