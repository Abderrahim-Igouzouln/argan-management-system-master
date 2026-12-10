package ma.argancoop.core.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import ma.argancoop.application.session.UserSession;
import ma.argancoop.modules.admin.domain.entities.AuditLog;
import ma.argancoop.modules.admin.domain.repositories.AuditLogRepository;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Aspect
@Component
@RequiredArgsConstructor
public class AuditInterceptor {

    private static final Logger log = LoggerFactory.getLogger(AuditInterceptor.class);

    private final UserSession userSession;
    private final AuditLogRepository auditLogRepository;
    private final ObjectMapper objectMapper;

    @Around("@annotation(ma.argancoop.shared.authorization.RequiresPermission)")
    public Object audit(ProceedingJoinPoint pjp) throws Throwable {
        long start = System.currentTimeMillis();
        Object result = pjp.proceed();
        long duration = System.currentTimeMillis() - start;

        try {
            AuditLog auditLog = AuditLog.builder()
                    .userId(userSession.getUserId() != null ? userSession.getUserId().toString() : "SYSTEM")
                    .action(pjp.getSignature().getName())
                    .entityType(pjp.getTarget().getClass().getSimpleName())
                    .details("Duration: " + duration + "ms | Args: " + sanitize(pjp.getArgs()))
                    .timestamp(LocalDateTime.now())
                    .build();

            auditLogRepository.save(auditLog);
        } catch (Exception e) {
            log.warn("Failed to persist audit log: {}", e.getMessage());
        }

        return result;
    }

    private String sanitize(Object value) {
        if (value == null) return "null";
        String str = value.toString();
        if (str.contains("password") || str.contains("token") || str.contains("secret")) {
            return "[REDACTED]";
        }
        return str.length() > 500 ? str.substring(0, 500) + "..." : str;
    }
}
