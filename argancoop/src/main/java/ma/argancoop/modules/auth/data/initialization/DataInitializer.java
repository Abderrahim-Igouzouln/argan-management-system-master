package ma.argancoop.modules.auth.data.initialization;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ma.argancoop.core.security.PasswordHasher;
import ma.argancoop.modules.auth.data.entities.UserJpaEntity;
import ma.argancoop.modules.auth.data.repositories.UserJpaRepository;
import ma.argancoop.shared.constants.Roles;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer {

    private static final String PASSWORD = "admin123";

    private final UserJpaRepository userRepository;
    private final PasswordHasher passwordHasher;

    @EventListener(ApplicationReadyEvent.class)
    @Transactional
    public void init() {
        if (userRepository.count() > 0) {
            log.info("Users already exist in database — skipping seed.");
            return;
        }

        log.info("No users found — seeding default accounts...");
        String hash = passwordHasher.hash(PASSWORD.toCharArray());

        userRepository.save(user("admin", hash, "admin@argancoop.ma", Roles.SUPER_ADMIN, "*"));
        userRepository.save(user("gestionnaire", hash, "gestionnaire@argancoop.ma", Roles.MANAGER,
                "commandes,clients,produits,fournisseurs,rapports"));
        userRepository.save(user("agent", hash, "agent@argancoop.ma", Roles.AGENT,
                "commandes,clients,produits,stock"));
        userRepository.save(user("lecteur", hash, "lecteur@argancoop.ma", Roles.LECTEUR, "consultation"));

        log.info("Seeded {} user(s).", userRepository.count());
    }

    private UserJpaEntity user(String username, String hash, String email, Roles role, String permissions) {
        return UserJpaEntity.builder()
                .username(username)
                .passwordHash(hash)
                .email(email)
                .role(role)
                .permissions(permissions)
                .active(true)
                .build();
    }
}
