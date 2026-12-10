package ma.argancoop.modules.notifications.data.models;

public record NotificationDTO(
    Long id,
    String message,
    Boolean lu
) {}
