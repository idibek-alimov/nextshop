package tj.nextshop.user.adapter.out.cache;


import tj.nextshop.user.application.port.out.CacheRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Optional;

@Slf4j
@Component
@RequiredArgsConstructor
public class RedisCacheAdapter implements CacheRepository {

    private final StringRedisTemplate redisTemplate;

    @Override
    public void save(String key, String value, Duration expiration) {
        try {
            redisTemplate.opsForValue().set(key, value, expiration);
            log.debug("Saved to cache: {}", key);
        } catch (Exception e) {
            log.error("Error saving to cache", e);
        }
    }

    @Override
    public Optional<String> get(String key) {
        try {
            String value = redisTemplate.opsForValue().get(key);
            log.debug("Retrieved from cache: {}", key);
            return Optional.ofNullable(value);
        } catch (Exception e) {
            log.error("Error getting from cache", e);
            return Optional.empty();
        }
    }

    @Override
    public void delete(String key) {
        try {
            redisTemplate.delete(key);
            log.debug("Deleted from cache: {}", key);
        } catch (Exception e) {
            log.error("Error deleting from cache", e);
        }
    }

    @Override
    public boolean exists(String key) {
        try {
            Boolean exists = redisTemplate.hasKey(key);
            return Boolean.TRUE.equals(exists);
        } catch (Exception e) {
            log.error("Error checking cache existence", e);
            return false;
        }
    }
}
