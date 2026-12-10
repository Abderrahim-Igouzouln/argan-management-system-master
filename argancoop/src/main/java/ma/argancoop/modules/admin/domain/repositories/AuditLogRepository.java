package ma.argancoop.modules.admin.domain.repositories;

import ma.argancoop.modules.admin.domain.entities.AuditLog;
import java.util.List;

/**
 * Repository interface for audit log data access.
 */
public interface AuditLogRepository {
    AuditLog save(AuditLog auditLog);
    List<AuditLog> findAll();
}
