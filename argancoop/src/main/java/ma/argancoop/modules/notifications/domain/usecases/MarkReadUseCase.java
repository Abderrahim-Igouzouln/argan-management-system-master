package ma.argancoop.modules.notifications.domain.usecases;

/**
 * Use case interface for marking notifications as read.
 */
public interface MarkReadUseCase {
    void execute(Long notificationId);
}
