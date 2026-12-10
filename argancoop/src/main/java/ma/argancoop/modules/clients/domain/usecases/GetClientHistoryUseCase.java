package ma.argancoop.modules.clients.domain.usecases;

/**
 * Use case interface for retrieving client history.
 */
public interface GetClientHistoryUseCase {
    Object execute(Long clientId);
}
