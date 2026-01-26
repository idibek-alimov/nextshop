package tj.nextshop.cart.application.port.out;

import tj.nextshop.cart.domain.model.Cart;

import java.util.Optional;

public interface CartRepository {

    void save(Cart cart);

    Optional<Cart> findByUserId(String userId);

    void deleteByUserId(String userId);

    boolean exists(String userId);

    Long getTimeToLive(String userId);

    void refreshTtl(String userId);
}
