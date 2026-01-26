package tj.nextshop.cart.adapter.out.cache;


import tj.nextshop.cart.application.port.out.CartRepository;
import tj.nextshop.cart.domain.model.Cart;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
@RequiredArgsConstructor
public class RedisCartAdapter implements CartRepository {

    private final RedisTemplate<String, Cart> cartRedisTemplate;

    @Value("${cart.redis.key-prefix:cart:}")
    private String keyPrefix;

    @Value("${cart.expiration.days:7}")
    private int expirationDays;

    @Override
    public void save(Cart cart) {
        String key = keyPrefix + cart.getUserId();

        // Set expiration date
        cart.setExpiresAt(LocalDateTime.now().plusDays(expirationDays));
        cart.setUpdatedAt(LocalDateTime.now());

        // Save to Redis with TTL
        cartRedisTemplate.opsForValue().set(key, cart);
        cartRedisTemplate.expire(key, Duration.ofDays(expirationDays));

        log.debug("Cart saved for user: {} with TTL: {} days", cart.getUserId(), expirationDays);
    }

    @Override
    public Optional<Cart> findByUserId(String userId) {
        String key = keyPrefix + userId;
        Cart cart = cartRedisTemplate.opsForValue().get(key);

        if (cart != null) {
            // Refresh TTL on access
            cartRedisTemplate.expire(key, Duration.ofDays(expirationDays));
            log.debug("Cart found and TTL refreshed for user: {}", userId);
            return Optional.of(cart);
        }

        log.debug("Cart not found for user: {}", userId);
        return Optional.empty();
    }

    @Override
    public void deleteByUserId(String userId) {
        String key = keyPrefix + userId;
        cartRedisTemplate.delete(key);
        log.debug("Cart deleted for user: {}", userId);
    }

    @Override
    public boolean exists(String userId) {
        String key = keyPrefix + userId;
        Boolean exists = cartRedisTemplate.hasKey(key);
        return Boolean.TRUE.equals(exists);
    }

    @Override
    public Long getTimeToLive(String userId) {
        String key = keyPrefix + userId;
        return cartRedisTemplate.getExpire(key, TimeUnit.SECONDS);
    }

    @Override
    public void refreshTtl(String userId) {
        String key = keyPrefix + userId;
        cartRedisTemplate.expire(key, Duration.ofDays(expirationDays));
        log.debug("TTL refreshed for user: {}", userId);
    }
}