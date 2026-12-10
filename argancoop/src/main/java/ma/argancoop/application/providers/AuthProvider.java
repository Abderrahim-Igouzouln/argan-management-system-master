package ma.argancoop.application.providers;

import lombok.RequiredArgsConstructor;
import ma.argancoop.application.session.UserSession;
import ma.argancoop.modules.auth.domain.entities.User;
import ma.argancoop.modules.auth.domain.usecases.LoginUseCase;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AuthProvider {

    private final LoginUseCase loginUseCase;
    private final UserSession userSession;

    public boolean authenticate(String username, char[] password) {
        try {
            var result = loginUseCase.execute(new LoginUseCase.Input(username, password));
            User user = result.user();
            userSession.login(
                    user.getId(),
                    user.getUsername(),
                    user.getRole(),
                    user.getPermissionStrings()
            );
            return true;
        } catch (SecurityException e) {
            return false;
        }
    }

    public boolean isLoggedIn() {
        return userSession.isLoggedIn();
    }

    public UserSession getSession() {
        return userSession;
    }
}
