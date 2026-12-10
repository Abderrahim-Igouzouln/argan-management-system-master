package ma.argancoop.modules.matieres.domain.usecases;

import ma.argancoop.modules.matieres.domain.entities.AchatMatiere;

/**
 * Use case interface for recording a raw material purchase.
 */
public interface EnregistrerAchatUseCase {
    AchatMatiere execute(AchatMatiere achat);
}
