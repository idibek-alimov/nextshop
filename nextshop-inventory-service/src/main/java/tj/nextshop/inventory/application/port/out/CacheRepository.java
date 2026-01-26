package tj.nextshop.inventory.application.port.out;

import java.time.Duration;
import java.util.Optional;

public interface CacheRepository {

    <T> void save(String key, T value, Duration ttl);

    <T> Optional<T> get(String key, Class<T> type);

    void delete(String key);

    void deletePattern(String pattern);
}