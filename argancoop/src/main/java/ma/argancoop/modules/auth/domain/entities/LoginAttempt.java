package ma.argancoop.modules.auth.domain.entities;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder
public class LoginAttempt {
    private final UUID id;
    private final UUID userId;
    private final String username;
    private final boolean success;
    private final String ipAddress;
    private final LocalDateTime timestamp;
    private final String failureReason;
}
