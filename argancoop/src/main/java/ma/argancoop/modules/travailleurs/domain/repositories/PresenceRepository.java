package ma.argancoop.modules.travailleurs.domain.repositories;

import ma.argancoop.modules.travailleurs.domain.entities.Presence;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface PresenceRepository {
    Presence save(Presence presence);
    List<Presence> findByTravailleurId(UUID travailleurId);
    List<Presence> findByTravailleurIdAndDateBetween(UUID travailleurId, LocalDate debut, LocalDate fin);
}
