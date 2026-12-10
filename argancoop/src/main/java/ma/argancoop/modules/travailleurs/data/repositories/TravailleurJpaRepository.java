package ma.argancoop.modules.travailleurs.data.repositories;

import ma.argancoop.modules.travailleurs.data.entities.TravailleurJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface TravailleurJpaRepository extends JpaRepository<TravailleurJpaEntity, UUID> {
    List<TravailleurJpaEntity> findByActif(boolean actif);
}
