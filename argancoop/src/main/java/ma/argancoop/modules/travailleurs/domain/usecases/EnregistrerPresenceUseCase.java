package ma.argancoop.modules.travailleurs.domain.usecases;

import ma.argancoop.modules.travailleurs.domain.entities.Presence;

/**
 * Use case interface for recording attendance.
 */
public interface EnregistrerPresenceUseCase {
    Presence execute(Presence presence);
}
