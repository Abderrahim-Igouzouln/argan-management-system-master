package ma.argancoop.modules.admin.domain.usecases;

import ma.argancoop.modules.admin.domain.entities.AuditLog;
import java.util.List;

/**
 * Use case interface for retrieving audit logs.
 */
public interface GetAuditLogsUseCase {
    List<AuditLog> execute();
}
