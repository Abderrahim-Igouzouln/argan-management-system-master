package ma.argancoop.modules.admin.data.repositories;

import ma.argancoop.modules.admin.domain.entities.AuditLog;
import ma.argancoop.modules.admin.domain.repositories.AuditLogRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

/**
 * Implementation of AuditLogRepository.
 */
@Repository
public class AuditLogRepositoryImpl implements AuditLogRepository {

    @Override
    public AuditLog save(AuditLog auditLog) {
        return null;
    }

    @Override
    public List<AuditLog> findAll() {
        return List.of();
    }
}
