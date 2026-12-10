package ma.argancoop.modules.clients.domain.usecases;

import ma.argancoop.modules.clients.domain.entities.Client;
import ma.argancoop.modules.clients.domain.repositories.ClientRepository;
import org.springframework.stereotype.Service;

/**
 * Implementation of CreateClientUseCase.
 */
@Service
public class CreateClientUseCaseImpl implements CreateClientUseCase {

    private final ClientRepository clientRepository;

    public CreateClientUseCaseImpl(ClientRepository clientRepository) {
        this.clientRepository = clientRepository;
    }

    @Override
    public Client execute(Client client) {
        return clientRepository.save(client);
    }
}
