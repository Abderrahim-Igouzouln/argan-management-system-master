package ma.argancoop.modules.auth.domain.entities;

import lombok.Builder;
import lombok.Getter;
import ma.argancoop.shared.constants.Roles;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;

@Getter
@Builder
public class User {
    private final UUID id;
    private String username;
    private String email;
    private String passwordHash;
    private Roles role;
    private Set<String> permissions;
    private boolean active;
    private int failedLoginAttempts;
    private LocalDateTime lockedUntil;
    private LocalDateTime lastLogin;
    private final LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public boolean isLocked() {
        return lockedUntil != null && LocalDateTime.now().isBefore(lockedUntil);
    }

    public void incrementFailedAttempts() {
        this.failedLoginAttempts++;
        if (this.failedLoginAttempts >= 5) {
            this.lockedUntil = LocalDateTime.now().plusMinutes(15 * (long) Math.pow(2, failedLoginAttempts - 5));
        }
    }

    public void resetLoginAttempts() {
        this.failedLoginAttempts = 0;
        this.lockedUntil = null;
    }

    public void updateLastLogin() {
        this.lastLogin = LocalDateTime.now();
    }

    public Set<String> getPermissionStrings() {
        return permissions;
    }
}
