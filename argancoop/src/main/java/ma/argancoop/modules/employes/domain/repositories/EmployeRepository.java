package ma.argancoop.modules.employes.domain.repositories;

import ma.argancoop.modules.employes.domain.entities.Employe;
import ma.argancoop.modules.employes.domain.entities.Poste;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EmployeRepository {
    Employe save(Employe employe);
    Optional<Employe> findById(UUID id);
    List<Employe> findAll();
    List<Employe> findByPoste(Poste poste);
    List<Employe> findByActif(boolean actif);
}
