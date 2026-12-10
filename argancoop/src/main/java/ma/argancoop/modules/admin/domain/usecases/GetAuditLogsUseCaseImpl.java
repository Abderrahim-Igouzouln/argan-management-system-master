package ma.argancoop.modules.admin.domain.usecases;

import ma.argancoop.modules.admin.domain.entities.AuditLog;
import ma.argancoop.modules.admin.domain.repositories.AuditLogRepository;
import org.springframework.stereotype.Service;
import java.util.List;

/**
 * Implementation of GetAuditLogsUseCase.
 */
@Service
public class GetAuditLogsUseCaseImpl implements GetAuditLogsUseCase {

    private final AuditLogRepository auditLogRepository;

    public GetAuditLogsUseCaseImpl(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    @Override
    public List<AuditLog> execute() {
        return auditLogRepository.findAll();
    }
}
