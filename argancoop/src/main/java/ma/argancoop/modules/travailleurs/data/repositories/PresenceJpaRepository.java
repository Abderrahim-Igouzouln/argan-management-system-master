package ma.argancoop.modules.travailleurs.data.repositories;

import ma.argancoop.modules.travailleurs.data.entities.PresenceJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Repository
public interface PresenceJpaRepository extends JpaRepository<PresenceJpaEntity, UUID> {
    List<PresenceJpaEntity> findByTravailleurId(UUID travailleurId);
    List<PresenceJpaEntity> findByTravailleurIdAndDateBetween(UUID travailleurId, LocalDate debut, LocalDate fin);
}
