package tj.nextshop.gateway.security;

import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class JwtTokenValidator {

    private final JwtUtil jwtUtil;

    public boolean validateTokenAndClaims(String token, List<String> requiredRoles) {
        try {
            if (!jwtUtil.validateToken(token)) {
                return false;
            }

            if (requiredRoles == null || requiredRoles.isEmpty()) {
                return true;
            }

            Claims claims = jwtUtil.extractAllClaims(token);
            String userRole = claims.get("role", String.class);

            return requiredRoles.contains(userRole);
        } catch (Exception e) {
            log.error("Token validation failed: {}", e.getMessage());
            return false;
        }
    }

    public String extractUserId(String token) {
        Claims claims = jwtUtil.extractAllClaims(token);
        return claims.getSubject();
    }

    public String extractUserRole(String token) {
        Claims claims = jwtUtil.extractAllClaims(token);
        return claims.get("role", String.class);
    }

    public String extractUserEmail(String token) {
        Claims claims = jwtUtil.extractAllClaims(token);
        return claims.get("email", String.class);
    }
}
