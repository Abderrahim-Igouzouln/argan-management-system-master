package ma.argancoop.modules.travailleurs.data.datasources;

import lombok.RequiredArgsConstructor;
import ma.argancoop.modules.travailleurs.data.entities.TravailleurJpaEntity;
import ma.argancoop.modules.travailleurs.data.repositories.TravailleurJpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class TravailleurLocalDataSource {

    private final TravailleurJpaRepository jpaRepository;

    public TravailleurJpaEntity save(TravailleurJpaEntity entity) {
        return jpaRepository.save(entity);
    }

    public Optional<TravailleurJpaEntity> findById(UUID id) {
        return jpaRepository.findById(id);
    }

    public List<TravailleurJpaEntity> findAll() {
        return jpaRepository.findAll();
    }

    public List<TravailleurJpaEntity> findByActif(boolean actif) {
        return jpaRepository.findByActif(actif);
    }
}
