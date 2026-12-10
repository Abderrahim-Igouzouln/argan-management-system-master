package ma.argancoop.core.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import ma.argancoop.modules.admin.data.entities.RevokedTokenJpaEntity;
import ma.argancoop.modules.admin.data.repositories.RevokedTokenJpaRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class JwtService {

    private static final long EXPIRATION_HOURS = 8;
    private static final long REFRESH_THRESHOLD_HOURS = 4;

    private final SecretKey signingKey;
    private final Set<String> blacklistedTokens = ConcurrentHashMap.newKeySet();
    private final RevokedTokenJpaRepository revokedTokenRepo;

    public JwtService(@Value("${jwt.secret:ArganCoopDefaultSecretKeyForDevelopmentOnly2024!}") String secret,
                      RevokedTokenJpaRepository revokedTokenRepo) {
        this.signingKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.revokedTokenRepo = revokedTokenRepo;
    }

    public String generateToken(String userId, String role, java.util.Set<String> permissions) {
        Instant now = Instant.now();
        String jti = UUID.randomUUID().toString();
        return Jwts.builder()
                .id(jti)
                .subject(userId)
                .claim("role", role)
                .claim("permissions", permissions)
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plus(EXPIRATION_HOURS, ChronoUnit.HOURS)))
                .signWith(signingKey)
                .compact();
    }

    public String refreshToken(String token) {
        Claims claims = parseToken(token);
        return generateToken(
                claims.getSubject(),
                claims.get("role", String.class),
                Set.copyOf(claims.get("permissions", java.util.List.class))
        );
    }

    public boolean validateToken(String token) {
        try {
            if (blacklistedTokens.contains(token)) return false;
            Claims claims = parseToken(token);
            String jti = claims.getId();
            if (jti != null && revokedTokenRepo.existsByJti(jti)) {
                return false;
            }
            return true;
        } catch (JwtException e) {
            return false;
        }
    }

    public Claims parseToken(String token) {
        return Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public boolean isExpiringSoon(String token) {
        try {
            Claims claims = parseToken(token);
            Instant exp = claims.getExpiration().toInstant();
            return Instant.now().plus(REFRESH_THRESHOLD_HOURS, ChronoUnit.HOURS).isAfter(exp);
        } catch (JwtException e) {
            return true;
        }
    }

    public void invalidateToken(String token) {
        if (token != null) {
            blacklistedTokens.add(token);
            revokeToken(token, "LOGOUT");
        }
    }

    public void revokeToken(String token, String reason) {
        try {
            Claims claims = parseToken(token);
            String jti = claims.getId();
            if (jti != null) {
                RevokedTokenJpaEntity revoked = RevokedTokenJpaEntity.builder()
                        .jti(jti)
                        .userId(UUID.fromString(claims.getSubject()))
                        .revokedAt(LocalDateTime.now())
                        .expiresAt(claims.getExpiration().toInstant()
                                .atZone(ZoneId.systemDefault()).toLocalDateTime())
                        .reason(reason)
                        .build();
                revokedTokenRepo.save(revoked);
            }
        } catch (Exception ignored) {
        }
    }
}
