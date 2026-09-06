package gov.in.ncpor.polaris.common.aspect;

import gov.in.ncpor.polaris.domain.entity.ActivityLog;
import gov.in.ncpor.polaris.domain.entity.User;
import gov.in.ncpor.polaris.domain.repository.ActivityLogRepository;
import gov.in.ncpor.polaris.domain.repository.UserRepository;
import gov.in.ncpor.polaris.security.UserPrincipal;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Locale;
import java.util.UUID;

/**
 * Enterprise AOP Aspect automatically auditing mutating operations (POST, PUT, DELETE).
 * Records acting user, action description, target entity type, entity identifier, and remote IP address.
 */
@Aspect
@Component
public class AuditTrailAspect {

    private static final Logger log = LoggerFactory.getLogger(AuditTrailAspect.class);

    private final ActivityLogRepository activityLogRepository;
    private final UserRepository userRepository;

    public AuditTrailAspect(ActivityLogRepository activityLogRepository,
                            UserRepository userRepository) {
        this.activityLogRepository = activityLogRepository;
        this.userRepository = userRepository;
    }

    /**
     * Pointcut capturing mutating controller endpoints.
     */
    @Pointcut("@annotation(org.springframework.web.bind.annotation.PostMapping) || " +
              "@annotation(org.springframework.web.bind.annotation.PutMapping) || " +
              "@annotation(org.springframework.web.bind.annotation.DeleteMapping)")
    public void mutatingControllerMethods() {}

    /**
     * Intercepts after successful execution of mutating operations and writes audit record.
     */
    @AfterReturning(pointcut = "mutatingControllerMethods()", returning = "result")
    public void logAuditTrail(JoinPoint joinPoint, Object result) {
        try {
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes == null) {
                return;
            }

            HttpServletRequest request = attributes.getRequest();
            String httpMethod = request.getMethod();
            String uri = request.getRequestURI();

            // Skip logging internal auth login or health pings
            if (uri.contains("/auth/") || uri.contains("/health") || uri.contains("/vaani/translate")) {
                return;
            }

            String ipAddress = getClientIp(request);
            User user = resolveCurrentUser();
            String entityType = extractEntityType(uri);
            String action = httpMethod + " " + joinPoint.getSignature().getName();
            UUID entityId = extractEntityId(joinPoint, uri);

            ActivityLog logEntry = new ActivityLog();
            logEntry.setUser(user);
            logEntry.setAction(action);
            logEntry.setEntityType(entityType);
            logEntry.setEntityId(entityId);
            logEntry.setDetails("Path: " + uri + " | Executed: " + joinPoint.getSignature().toShortString());
            logEntry.setIpAddress(ipAddress);

            activityLogRepository.save(logEntry);
            log.debug("Audit record logged: [{}] {} on {} by {}", httpMethod, action, entityType,
                    user != null ? user.getEmail() : "anonymous");
        } catch (Exception e) {
            // Fail-safe: Audit logging should never fail or block the client's business transaction
            log.warn("Failed to record audit log: {}", e.getMessage());
        }
    }

    private User resolveCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            return null;
        }

        Object principal = auth.getPrincipal();
        if (principal instanceof UserPrincipal up) {
            if (up.getId() != null) {
                return userRepository.findById(up.getId()).orElse(null);
            }
            if (up.getEmail() != null) {
                return userRepository.findByEmail(up.getEmail()).orElse(null);
            }
        }

        String username = auth.getName();
        if (username != null && !username.equals("anonymousUser")) {
            return userRepository.findByEmail(username).orElse(null);
        }

        return null;
    }

    private String extractEntityType(String uri) {
        String lower = uri.toLowerCase(Locale.ROOT);
        if (lower.contains("/expedition")) return "EXPEDITION";
        if (lower.contains("/publication")) return "PUBLICATION";
        if (lower.contains("/dataset")) return "DATASET";
        if (lower.contains("/media")) return "MEDIA";
        if (lower.contains("/outreach")) return "OUTREACH";
        if (lower.contains("/workspace")) return "WORKSPACE";
        if (lower.contains("/bookmark")) return "BOOKMARK";
        if (lower.contains("/api-key")) return "API_KEY";
        if (lower.contains("/embedding")) return "EMBEDDING";
        return "GENERAL";
    }

    private UUID extractEntityId(JoinPoint joinPoint, String uri) {
        // Try parsing UUID from method arguments
        for (Object arg : joinPoint.getArgs()) {
            if (arg instanceof UUID u) {
                return u;
            }
            if (arg instanceof String s) {
                try {
                    return UUID.fromString(s);
                } catch (IllegalArgumentException ignored) {
                }
            }
        }

        // Try extracting UUID pattern from URI
        String[] parts = uri.split("/");
        for (String part : parts) {
            try {
                return UUID.fromString(part);
            } catch (IllegalArgumentException ignored) {
            }
        }

        return null;
    }

    private String getClientIp(HttpServletRequest request) {
        String xfHeader = request.getHeader("X-Forwarded-For");
        if (xfHeader == null || xfHeader.isBlank() || "unknown".equalsIgnoreCase(xfHeader)) {
            return request.getRemoteAddr();
        }
        return xfHeader.split(",")[0].trim();
    }
}
