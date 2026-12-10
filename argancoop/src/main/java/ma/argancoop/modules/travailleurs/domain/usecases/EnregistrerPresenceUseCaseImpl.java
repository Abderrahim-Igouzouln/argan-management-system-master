package ma.argancoop.modules.travailleurs.domain.usecases;

import ma.argancoop.modules.travailleurs.domain.entities.Presence;
import ma.argancoop.modules.travailleurs.domain.repositories.PresenceRepository;
import org.springframework.stereotype.Service;

/**
 * Implementation of EnregistrerPresenceUseCase.
 */
@Service
public class EnregistrerPresenceUseCaseImpl implements EnregistrerPresenceUseCase {

    private final PresenceRepository presenceRepository;

    public EnregistrerPresenceUseCaseImpl(PresenceRepository presenceRepository) {
        this.presenceRepository = presenceRepository;
    }

    @Override
    public Presence execute(Presence presence) {
        return presenceRepository.save(presence);
    }
}
