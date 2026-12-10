package ma.argancoop.modules.matieres.domain.usecases;

import ma.argancoop.modules.matieres.domain.entities.MatierePremiere;

/**
 * Use case interface for creating a raw material.
 */
public interface CreateMatiereUseCase {
    MatierePremiere execute(MatierePremiere matiere);
}
