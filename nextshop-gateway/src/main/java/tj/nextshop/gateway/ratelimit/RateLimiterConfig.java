package tj.nextshop.gateway.ratelimit;


import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.ratelimit.KeyResolver;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import reactor.core.publisher.Mono;

import java.util.Objects;

@Slf4j
@Configuration
@RequiredArgsConstructor
public class RateLimiterConfig {

    /**
     * Rate limiting based on IP address
     */
    @Primary
    @Bean
    public KeyResolver ipKeyResolver() {
        return exchange -> {
            String ip = Objects.requireNonNull(
                    exchange.getRequest().getRemoteAddress()
            ).getAddress().getHostAddress();
            log.debug("Rate limiting for IP: {}", ip);
            return Mono.just(ip);
        };
    }

    /**
     * Rate limiting based on user ID (from JWT claims)
     */
    @Bean
    public KeyResolver userKeyResolver() {
        return exchange -> {
            String userId = exchange.getRequest().getHeaders().getFirst("X-User-Id");
            if (userId != null) {
                log.debug("Rate limiting for User ID: {}", userId);
                return Mono.just(userId);
            }
            // Fallback to IP if no user ID
            String ip = Objects.requireNonNull(
                    exchange.getRequest().getRemoteAddress()
            ).getAddress().getHostAddress();
            log.debug("Rate limiting for IP (no user): {}", ip);
            return Mono.just(ip);
        };
    }

    /**
     * Rate limiting based on API key (if provided)
     */
    @Bean
    public KeyResolver apiKeyResolver() {
        return exchange -> {
            String apiKey = exchange.getRequest().getHeaders().getFirst("X-API-Key");
            if (apiKey != null) {
                log.debug("Rate limiting for API Key: {}", apiKey);
                return Mono.just(apiKey);
            }
            // Fallback to IP if no API key
            String ip = Objects.requireNonNull(
                    exchange.getRequest().getRemoteAddress()
            ).getAddress().getHostAddress();
            log.debug("Rate limiting for IP (no API key): {}", ip);
            return Mono.just(ip);
        };
    }
}
