package ma.argancoop.modules.admin.data.mappers;

import ma.argancoop.modules.admin.data.entities.AuditLogJpaEntity;
import ma.argancoop.modules.admin.data.models.AuditLogDTO;
import ma.argancoop.modules.admin.domain.entities.AuditLog;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface AuditLogMapper {

    AuditLog toDomain(AuditLogJpaEntity entity);

    AuditLogJpaEntity toJpa(AuditLog domain);

    AuditLogDTO toDto(AuditLog domain);
}
