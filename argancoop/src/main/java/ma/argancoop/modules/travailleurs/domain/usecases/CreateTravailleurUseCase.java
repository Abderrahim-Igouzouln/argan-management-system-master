package ma.argancoop.modules.travailleurs.domain.usecases;

import ma.argancoop.modules.travailleurs.domain.entities.Travailleur;

/**
 * Use case interface for creating a worker.
 */
public interface CreateTravailleurUseCase {
    Travailleur execute(Travailleur travailleur);
}
