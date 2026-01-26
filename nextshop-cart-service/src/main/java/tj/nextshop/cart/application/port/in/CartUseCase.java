package tj.nextshop.cart.application.port.in;


import tj.nextshop.cart.domain.model.Cart;
import tj.nextshop.cart.domain.model.CartItem;

public interface CartUseCase {

    Cart getCart(String userId);

    Cart addItem(String userId, CartItem item);

    Cart updateItemQuantity(String userId, String productId, Integer quantity);

    Cart removeItem(String userId, String productId);

    void clearCart(String userId);

    Long getCartTtl(String userId);
}