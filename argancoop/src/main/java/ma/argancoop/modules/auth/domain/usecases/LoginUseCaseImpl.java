package ma.argancoop.modules.auth.domain.usecases;

import lombok.RequiredArgsConstructor;
import ma.argancoop.core.security.JwtService;
import ma.argancoop.core.security.PasswordHasher;
import ma.argancoop.modules.auth.domain.entities.User;
import ma.argancoop.modules.auth.domain.repositories.UserRepository;
import org.springframework.stereotype.Component;

import java.util.Arrays;

@Component
@RequiredArgsConstructor
public class LoginUseCaseImpl implements LoginUseCase {

    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher;
    private final JwtService jwtService;

    @Override
    public Output execute(Input input) {
        var userOpt = userRepository.findByUsername(input.username());
        if (userOpt.isEmpty()) {
            clearPassword(input.password());
            throw new SecurityException("Identifiants invalides");
        }

        User user = userOpt.get();

        if (!user.isActive()) {
            clearPassword(input.password());
            throw new SecurityException("Compte désactivé");
        }

        if (user.isLocked()) {
            clearPassword(input.password());
            throw new SecurityException("Compte verrouillé. Réessayez plus tard.");
        }

        if (!passwordHasher.verify(input.password(), user.getPasswordHash())) {
            user.incrementFailedAttempts();
            userRepository.save(user);
            clearPassword(input.password());
            throw new SecurityException("Identifiants invalides");
        }

        user.resetLoginAttempts();
        user.updateLastLogin();
        userRepository.save(user);

        String token = jwtService.generateToken(
                user.getId().toString(),
                user.getRole().name(),
                user.getPermissions()
        );

        clearPassword(input.password());
        return new Output(user, token);
    }

    private void clearPassword(char[] password) {
        if (password != null) Arrays.fill(password, '\0');
    }
}
