package ma.argancoop.modules.clients.domain.usecases;

import ma.argancoop.modules.clients.domain.repositories.ClientRepository;
import org.springframework.stereotype.Service;

/**
 * Implementation of GetClientHistoryUseCase.
 */
@Service
public class GetClientHistoryUseCaseImpl implements GetClientHistoryUseCase {

    private final ClientRepository clientRepository;

    public GetClientHistoryUseCaseImpl(ClientRepository clientRepository) {
        this.clientRepository = clientRepository;
    }

    @Override
    public Object execute(Long clientId) {
        return null;
    }
}
