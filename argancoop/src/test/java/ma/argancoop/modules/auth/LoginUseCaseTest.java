package ma.argancoop.modules.auth;

import ma.argancoop.core.security.JwtService;
import ma.argancoop.core.security.PasswordHasher;
import ma.argancoop.modules.admin.data.repositories.RevokedTokenJpaRepository;
import ma.argancoop.modules.auth.domain.entities.User;
import ma.argancoop.modules.auth.domain.repositories.UserRepository;
import ma.argancoop.modules.auth.domain.usecases.LoginUseCase;
import ma.argancoop.modules.auth.domain.usecases.LoginUseCaseImpl;
import ma.argancoop.shared.constants.Roles;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;

class LoginUseCaseTest {

    private UserRepository userRepository;
    private PasswordHasher passwordHasher;
    private JwtService jwtService;
    private LoginUseCaseImpl loginUseCase;

    @BeforeEach
    void setUp() {
        passwordHasher = new PasswordHasher();
        RevokedTokenJpaRepository revokedRepo = mock(RevokedTokenJpaRepository.class);
        jwtService = new JwtService("TestSecretKeyForUnitTestingOnly12345678", revokedRepo);
        userRepository = new UserRepository() {
            private User savedUser;
            @Override public Optional<User> findById(UUID id) { return Optional.ofNullable(savedUser); }
            @Override public Optional<User> findByUsername(String username) {
                if (savedUser != null && savedUser.getUsername().equals(username)) return Optional.of(savedUser);
                return Optional.empty();
            }
            @Override public Optional<User> findByEmail(String email) { return Optional.empty(); }
            @Override public java.util.List<User> findAll() { return java.util.List.of(); }
            @Override public User save(User user) { savedUser = user; return user; }
            @Override public void delete(User user) { savedUser = null; }
            @Override public boolean existsByUsername(String username) { return false; }
            @Override public boolean existsByEmail(String email) { return false; }
            @Override public long count() { return 0; }
        };
        loginUseCase = new LoginUseCaseImpl(userRepository, passwordHasher, jwtService);
    }

    @Test
    void execute_withValidCredentials_shouldReturnToken() {
        User user = User.builder()
                .id(UUID.randomUUID()).username("testuser").passwordHash(passwordHasher.hash("pass".toCharArray()))
                .role(Roles.AGENT).permissions(Set.of("read")).active(true)
                .failedLoginAttempts(0).lockedUntil(null).build();
        userRepository.save(user);
        var result = loginUseCase.execute(new LoginUseCase.Input("testuser", "pass".toCharArray()));
        assertThat(result).isNotNull();
        assertThat(result.token()).isNotNull();
        assertThat(jwtService.validateToken(result.token())).isTrue();
    }

    @Test
    void execute_withWrongPassword_shouldThrow() {
        User user = User.builder()
                .id(UUID.randomUUID()).username("testuser").passwordHash(passwordHasher.hash("realpass".toCharArray()))
                .role(Roles.AGENT).active(true).failedLoginAttempts(0).build();
        userRepository.save(user);
        assertThatThrownBy(() -> loginUseCase.execute(new LoginUseCase.Input("testuser", "wrongpass".toCharArray())))
                .isInstanceOf(SecurityException.class);
    }

    @Test
    void execute_withLockedUser_shouldThrow() {
        User user = User.builder()
                .id(UUID.randomUUID()).username("testuser").passwordHash("hash")
                .role(Roles.AGENT).active(true).lockedUntil(LocalDateTime.now().plusMinutes(30)).build();
        userRepository.save(user);
        assertThatThrownBy(() -> loginUseCase.execute(new LoginUseCase.Input("testuser", "pass".toCharArray())))
                .isInstanceOf(SecurityException.class);
    }

    @Test
    void execute_withInactiveUser_shouldThrow() {
        User user = User.builder()
                .id(UUID.randomUUID()).username("testuser").passwordHash("hash")
                .role(Roles.AGENT).active(false).build();
        userRepository.save(user);
        assertThatThrownBy(() -> loginUseCase.execute(new LoginUseCase.Input("testuser", "pass".toCharArray())))
                .isInstanceOf(SecurityException.class);
    }

    @Test
    void execute_withUnknownUsername_shouldThrow() {
        assertThatThrownBy(() -> loginUseCase.execute(new LoginUseCase.Input("unknown", "pass".toCharArray())))
                .isInstanceOf(SecurityException.class);
    }
}
