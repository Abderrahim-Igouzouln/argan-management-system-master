package ma.argancoop.modules.matieres.domain.repositories;

import ma.argancoop.modules.matieres.domain.entities.MatierePremiere;
import ma.argancoop.modules.matieres.domain.entities.TypeMatiere;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MatiereRepository {
    MatierePremiere save(MatierePremiere matiere);
    Optional<MatierePremiere> findById(UUID id);
    List<MatierePremiere> findAll();
    List<MatierePremiere> findByType(TypeMatiere type);
}
