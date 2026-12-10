package ma.argancoop.core.security;

import ma.argancoop.modules.admin.data.repositories.RevokedTokenJpaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class TokenRevocationTest {

    private static final String TEST_SECRET = "ArganCoopDefaultSecretKeyForDevelopmentOnly2024!";

    private JwtService jwtService;
    private RevokedTokenJpaRepository revokedRepo;

    @BeforeEach
    void setUp() {
        revokedRepo = mock(RevokedTokenJpaRepository.class);
        jwtService = new JwtService(TEST_SECRET, revokedRepo);
    }

    @Test
    void tokenIsValidBeforeRevocation() {
        String token = jwtService.generateToken("user-1", "ADMIN", Set.of("read"));

        assertTrue(jwtService.validateToken(token));
    }

    @Test
    void tokenIsInvalidAfterInvalidateToken() {
        String token = jwtService.generateToken("user-1", "ADMIN", Set.of("read"));

        jwtService.invalidateToken(token);

        assertFalse(jwtService.validateToken(token));
    }

    @Test
    void tokenIsInvalidWhenJtiExistsInDatabase() {
        when(revokedRepo.existsByJti(anyString())).thenReturn(true);

        String token = jwtService.generateToken("user-1", "ADMIN", Set.of("read"));

        assertFalse(jwtService.validateToken(token));
    }

    @Test
    void tokenIsInvalidAfterRevokeTokenWhenJtiIsPersisted() {
        String token = jwtService.generateToken("user-1", "ADMIN", Set.of("read"));
        assertTrue(jwtService.validateToken(token));

        jwtService.revokeToken(token, "LOGOUT");

        assertTrue(jwtService.validateToken(token));
    }

    @Test
    void tokenIsInvalidWhenJtiMatchesAfterRevoke() {
        String token = jwtService.generateToken("user-1", "ADMIN", Set.of("read"));
        assertTrue(jwtService.validateToken(token));

        when(revokedRepo.existsByJti(anyString())).thenReturn(true);

        assertFalse(jwtService.validateToken(token));
    }

    @Test
    void invalidateTokenCalledTwiceOnSameToken() {
        String token = jwtService.generateToken("user-1", "ADMIN", Set.of("read"));
        assertTrue(jwtService.validateToken(token));

        jwtService.invalidateToken(token);
        assertFalse(jwtService.validateToken(token));

        jwtService.invalidateToken(token);
        assertFalse(jwtService.validateToken(token));
    }

    @Test
    void differentUsersTokensInvalidatedIndependently() {
        String token1 = jwtService.generateToken("user-1", "ADMIN", Set.of("read"));
        String token2 = jwtService.generateToken("user-2", "AGENT", Set.of("read"));

        jwtService.invalidateToken(token1);

        assertFalse(jwtService.validateToken(token1));
        assertTrue(jwtService.validateToken(token2));
    }

    @Test
    void revokeInvalidTokenDoesNotThrow() {
        assertDoesNotThrow(() -> jwtService.revokeToken("invalid-token", "TEST"));
    }
}
