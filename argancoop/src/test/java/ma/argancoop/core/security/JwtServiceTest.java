package ma.argancoop.core.security;

import io.jsonwebtoken.Claims;
import ma.argancoop.modules.admin.data.repositories.RevokedTokenJpaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

class JwtServiceTest {

    private static final String TEST_SECRET = "ArganCoopDefaultSecretKeyForDevelopmentOnly2024!";

    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        RevokedTokenJpaRepository revokedRepo = mock(RevokedTokenJpaRepository.class);
        jwtService = new JwtService(TEST_SECRET, revokedRepo);
    }

    @Test
    void generateToken_shouldReturnValidToken() {
        String token = jwtService.generateToken("user-1", "ADMIN", Set.of("read", "write"));

        assertThat(token).isNotNull().isNotEmpty();
        assertThat(jwtService.validateToken(token)).isTrue();
    }

    @Test
    void validateToken_withValidToken_shouldReturnTrue() {
        String token = jwtService.generateToken("user-1", "ADMIN", Set.of("read"));

        boolean valid = jwtService.validateToken(token);

        assertThat(valid).isTrue();
    }

    @Test
    void validateToken_withInvalidToken_shouldReturnFalse() {
        boolean valid = jwtService.validateToken("invalid-token");

        assertThat(valid).isFalse();
    }

    @Test
    void parseToken_shouldContainCorrectUserId() {
        String token = jwtService.generateToken("user-42", "MANAGER", Set.of("read"));

        Claims claims = jwtService.parseToken(token);

        assertThat(claims.getSubject()).isEqualTo("user-42");
    }

    @Test
    void parseToken_shouldContainCorrectRole() {
        String token = jwtService.generateToken("user-1", "AGENT", Set.of("read"));

        Claims claims = jwtService.parseToken(token);

        assertThat(claims.get("role", String.class)).isEqualTo("AGENT");
    }

    @Test
    void invalidateToken_shouldBlacklistToken() {
        String token = jwtService.generateToken("user-1", "ADMIN", Set.of("read"));

        jwtService.invalidateToken(token);

        assertThat(jwtService.validateToken(token)).isFalse();
    }

    @Test
    void isExpiringSoon_withFreshToken_shouldReturnFalse() {
        String token = jwtService.generateToken("user-1", "ADMIN", Set.of("read"));

        boolean expiring = jwtService.isExpiringSoon(token);

        assertThat(expiring).isFalse();
    }

    @Test
    void isExpiringSoon_withInvalidToken_shouldReturnTrue() {
        boolean expiring = jwtService.isExpiringSoon("bad-token");

        assertThat(expiring).isTrue();
    }

    @Test
    void refreshToken_shouldGenerateNewValidToken() {
        String token = jwtService.generateToken("user-1", "ADMIN", Set.of("read", "write"));

        String refreshed = jwtService.refreshToken(token);

        assertThat(refreshed).isNotNull();
        assertThat(jwtService.validateToken(refreshed)).isTrue();
        Claims claims = jwtService.parseToken(refreshed);
        assertThat(claims.getSubject()).isEqualTo("user-1");
        assertThat(claims.get("role", String.class)).isEqualTo("ADMIN");
    }
}
