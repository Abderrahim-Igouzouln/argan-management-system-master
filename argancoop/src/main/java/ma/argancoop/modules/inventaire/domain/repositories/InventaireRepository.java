package ma.argancoop.modules.inventaire.domain.repositories;

import ma.argancoop.modules.inventaire.domain.entities.Inventaire;
import ma.argancoop.modules.inventaire.domain.entities.StatutInventaire;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface InventaireRepository {
    Optional<Inventaire> findById(UUID id);
    List<Inventaire> findAll();
    List<Inventaire> findByStatut(StatutInventaire statut);
    Inventaire save(Inventaire inventaire);
    void delete(Inventaire inventaire);
    long count();
}
