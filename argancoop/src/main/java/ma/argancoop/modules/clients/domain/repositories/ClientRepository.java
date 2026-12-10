package ma.argancoop.modules.clients.domain.repositories;

import ma.argancoop.modules.clients.domain.entities.Client;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for client data access.
 */
public interface ClientRepository {
    Client save(Client client);
    Optional<Client> findById(Long id);
    List<Client> findAll();
}
