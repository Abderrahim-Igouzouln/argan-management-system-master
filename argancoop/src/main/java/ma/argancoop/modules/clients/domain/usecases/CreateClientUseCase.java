package ma.argancoop.modules.clients.domain.usecases;

import ma.argancoop.modules.clients.domain.entities.Client;

/**
 * Use case interface for creating a client.
 */
public interface CreateClientUseCase {
    Client execute(Client client);
}
