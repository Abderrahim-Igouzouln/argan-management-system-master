package ma.argancoop.modules.fournisseurs.domain.repositories;

import ma.argancoop.modules.fournisseurs.domain.entities.Fournisseur;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for supplier data access.
 */
public interface FournisseurRepository {
    Fournisseur save(Fournisseur fournisseur);
    Optional<Fournisseur> findById(Long id);
    List<Fournisseur> findAll();
}
