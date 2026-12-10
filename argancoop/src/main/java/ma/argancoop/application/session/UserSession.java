package ma.argancoop.application.session;

import lombok.Getter;
import lombok.Setter;
import ma.argancoop.core.security.JwtService;
import ma.argancoop.shared.authorization.PermissionMapper;
import ma.argancoop.shared.constants.Roles;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Component
public class UserSession {

    @Getter @Setter
    private UUID userId;

    @Getter @Setter
    private String username;

    @Getter @Setter
    private Roles role;

    @Getter
    private final Set<String> permissions = new HashSet<>();

    @Getter @Setter
    private String jwtToken;

    @Getter @Setter
    private boolean loggedIn = false;

    @Autowired
    private JwtService jwtService;

    public void login(UUID userId, String username, Roles role, Set<String> permissions) {
        this.userId = userId;
        this.username = username;
        this.role = role;
        this.permissions.clear();
        this.permissions.addAll(PermissionMapper.expand(permissions));
        this.jwtToken = jwtService.generateToken(userId.toString(), role.name(), this.permissions);
        this.loggedIn = true;
    }

    public void logout() {
        jwtService.invalidateToken(jwtToken);
        this.userId = null;
        this.username = null;
        this.role = null;
        this.permissions.clear();
        this.jwtToken = null;
        this.loggedIn = false;
    }

    public boolean hasPermission(String permission) {
        if (permissions.contains("*")) return true;
        return permissions.contains(permission);
    }

    public boolean isAdmin() {
        return role == Roles.SUPER_ADMIN || role == Roles.ADMIN;
    }
}
