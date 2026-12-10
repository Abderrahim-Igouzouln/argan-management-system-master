package ma.argancoop.modules.matieres.domain.usecases;

import ma.argancoop.modules.matieres.domain.entities.MatierePremiere;
import java.util.List;

/**
 * Use case interface for retrieving all raw materials.
 */
public interface GetAllMatieresUseCase {
    List<MatierePremiere> execute();
}
