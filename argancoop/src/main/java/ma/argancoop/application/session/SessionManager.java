package ma.argancoop.application.session;

import lombok.RequiredArgsConstructor;
import ma.argancoop.application.navigation.NavigationManager;
import ma.argancoop.application.navigation.Route;
import ma.argancoop.core.security.JwtService;
import ma.argancoop.modules.auth.domain.entities.User;
import ma.argancoop.modules.auth.domain.usecases.LoginUseCase;
import ma.argancoop.shared.constants.Roles;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SessionManager {

    private final UserSession userSession;
    private final JwtService jwtService;
    private final NavigationManager navigationManager;
    private final LoginUseCase loginUseCase;

    /**
     * Authenticates a user. Returns null on success, or an i18n error key on failure.
     * Caller must invoke navigationManager.navigateTo(DASHBOARD) after a successful result.
     */
    public String authenticate(String username, char[] password) {
        try {
            var result = loginUseCase.execute(new LoginUseCase.Input(username, password));
            User user = result.user();
            userSession.login(
                    user.getId(),
                    user.getUsername(),
                    user.getRole(),
                    user.getPermissionStrings()
            );
            return null;
        } catch (SecurityException e) {
            String msg = e.getMessage();
            if (msg != null && msg.contains("verrouill")) return "login.error.locked";
            if (msg != null && msg.contains("désactiv"))   return "login.error.disabled";
            return "login.error.invalid";
        }
    }

    public void navigateToDashboard() {
        navigationManager.navigateTo(Route.DASHBOARD);
    }

    public void logout() {
        userSession.logout();
        navigationManager.invalidateAll();
        navigationManager.navigateTo(Route.LOGIN);
    }

    public void refreshSessionIfNeeded() {
        if (userSession.isLoggedIn() && jwtService.isExpiringSoon(userSession.getJwtToken())) {
            String newToken = jwtService.refreshToken(userSession.getJwtToken());
            userSession.setJwtToken(newToken);
        }
    }
}
