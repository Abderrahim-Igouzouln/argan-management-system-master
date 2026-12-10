package ma.argancoop.modules.employes.domain.repositories;

import ma.argancoop.modules.employes.domain.entities.FichePaie;

import java.util.List;
import java.util.UUID;

public interface FichePaieRepository {
    FichePaie save(FichePaie fichePaie);
    List<FichePaie> findByEmployeId(UUID employeId);
    List<FichePaie> findByEmployeIdAndMoisAndAnnee(UUID employeId, int mois, int annee);
}
