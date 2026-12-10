package ma.argancoop.application.navigation;

import ma.argancoop.application.session.UserSession;
import ma.argancoop.shared.authorization.PermissionChecker;
import ma.argancoop.shared.constants.Permissions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class RouteGuard {

    @Autowired
    private UserSession userSession;

    @Autowired
    private PermissionChecker permissionChecker;

    public boolean hasAccess(Route route) {
        if (userSession == null) return route == Route.LOGIN;
        if (!userSession.isLoggedIn()) {
            return route == Route.LOGIN;
        }
        return switch (route) {
            case LOGIN              -> false;
            case ADMIN              -> permissionChecker.hasPermission(Permissions.ADMIN_ACCESS);
            case PARAMETRES         -> permissionChecker.hasPermission(Permissions.SETTINGS_ACCESS) || userSession.isAdmin();
            case RAPPORTS           -> permissionChecker.hasPermission(Permissions.REPORT_VIEW) || userSession.isAdmin();
            case NOTIFICATIONS      -> permissionChecker.hasPermission(Permissions.NOTIFICATION_VIEW) || userSession.isAdmin();
            default                 -> true;
        };
    }
}
