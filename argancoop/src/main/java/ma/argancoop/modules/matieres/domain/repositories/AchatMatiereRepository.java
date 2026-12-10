package ma.argancoop.modules.matieres.domain.repositories;

import ma.argancoop.modules.matieres.domain.entities.AchatMatiere;
import java.util.List;

/**
 * Repository interface for raw material purchase data access.
 */
public interface AchatMatiereRepository {
    AchatMatiere save(AchatMatiere achat);
    List<AchatMatiere> findAll();
}
