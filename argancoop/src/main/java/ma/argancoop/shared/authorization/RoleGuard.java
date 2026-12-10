package ma.argancoop.shared.authorization;

import ma.argancoop.application.session.UserSession;
import ma.argancoop.shared.constants.Roles;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class RoleGuard {

    @Autowired
    private UserSession userSession;

    public boolean hasRole(Roles... roles) {
        if (userSession.getRole() == null) return false;
        Set<Roles> allowed = Arrays.stream(roles).collect(Collectors.toSet());
        return allowed.contains(userSession.getRole());
    }

    public boolean isAtLeast(Roles minimumRole) {
        if (userSession.getRole() == null) return false;
        return userSession.getRole().ordinal() <= minimumRole.ordinal();
    }

    public void requireRole(Roles... roles) {
        if (!hasRole(roles)) {
            throw new SecurityException("Access denied. Required roles: " + Arrays.toString(roles));
        }
    }
}
