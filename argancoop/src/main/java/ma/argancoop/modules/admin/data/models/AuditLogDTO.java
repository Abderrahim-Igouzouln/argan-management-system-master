package ma.argancoop.modules.admin.data.models;

public record AuditLogDTO(
    Long id,
    String action,
    String details
) {}
