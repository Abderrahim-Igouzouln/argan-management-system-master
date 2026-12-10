package ma.argancoop.shared.authorization;

import ma.argancoop.application.session.UserSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class PermissionChecker {

    @Autowired
    private UserSession userSession;

    public boolean hasPermission(String permission) {
        return userSession.hasPermission(permission);
    }

    public boolean hasAnyPermission(String... permissions) {
        for (String p : permissions) {
            if (userSession.hasPermission(p)) return true;
        }
        return false;
    }

    public boolean hasAllPermissions(String... permissions) {
        for (String p : permissions) {
            if (!userSession.hasPermission(p)) return false;
        }
        return true;
    }

    public void requirePermission(String permission) {
        if (!hasPermission(permission)) {
            throw new SecurityException("Access denied. Required permission: " + permission);
        }
    }
}
