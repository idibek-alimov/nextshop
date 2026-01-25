package tj.nextshop.user.application.port.out;


import java.time.Duration;
import java.util.Optional;

public interface CacheRepository {

    void save(String key, String value, Duration expiration);

    Optional<String> get(String key);

    void delete(String key);

    boolean exists(String key);
}