package ma.argancoop.modules.clients.data.datasources;

import ma.argancoop.modules.clients.data.entities.ClientJpaEntity;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

/**
 * Local data source for client data.
 */
@Repository
public class ClientLocalDataSource {

    public ClientJpaEntity save(ClientJpaEntity entity) {
        return null;
    }

    public Optional<ClientJpaEntity> findById(Long id) {
        return Optional.empty();
    }

    public List<ClientJpaEntity> findAll() {
        return List.of();
    }
}
