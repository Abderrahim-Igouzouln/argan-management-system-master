package ma.argancoop.modules.clients.data.repositories;

import ma.argancoop.modules.clients.data.datasources.ClientLocalDataSource;
import ma.argancoop.modules.clients.data.mappers.ClientMapper;
import ma.argancoop.modules.clients.domain.entities.Client;
import ma.argancoop.modules.clients.domain.repositories.ClientRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Implementation of ClientRepository.
 */
@Repository
public class ClientRepositoryImpl implements ClientRepository {

    private final ClientLocalDataSource dataSource;
    private final ClientMapper clientMapper;

    public ClientRepositoryImpl(ClientLocalDataSource dataSource, ClientMapper clientMapper) {
        this.dataSource = dataSource;
        this.clientMapper = clientMapper;
    }

    @Override
    public Client save(Client client) {
        var entity = clientMapper.toJpa(client);
        return clientMapper.toDomain(dataSource.save(entity));
    }

    @Override
    public Optional<Client> findById(Long id) {
        return dataSource.findById(id).map(clientMapper::toDomain);
    }

    @Override
    public List<Client> findAll() {
        return dataSource.findAll().stream()
                .map(clientMapper::toDomain)
                .collect(Collectors.toList());
    }
}
