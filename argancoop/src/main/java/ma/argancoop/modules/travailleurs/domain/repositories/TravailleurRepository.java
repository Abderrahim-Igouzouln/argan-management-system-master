package ma.argancoop.modules.travailleurs.domain.repositories;

import ma.argancoop.modules.travailleurs.domain.entities.Travailleur;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TravailleurRepository {
    Travailleur save(Travailleur travailleur);
    Optional<Travailleur> findById(UUID id);
    List<Travailleur> findAll();
    List<Travailleur> findByActif(boolean actif);
}
