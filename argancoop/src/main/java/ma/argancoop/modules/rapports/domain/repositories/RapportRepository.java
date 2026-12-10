package ma.argancoop.modules.rapports.domain.repositories;

import ma.argancoop.modules.rapports.domain.entities.Rapport;
import ma.argancoop.modules.rapports.domain.entities.TypeRapport;

import java.util.List;
import java.util.Optional;

public interface RapportRepository {
    Rapport save(Rapport rapport);
    List<Rapport> findAll();
    Optional<Rapport> findByType(TypeRapport type);
}
