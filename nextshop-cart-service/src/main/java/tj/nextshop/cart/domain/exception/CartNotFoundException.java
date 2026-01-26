package tj.nextshop.cart.domain.exception;

import tj.nextshop.common.exception.ResourceNotFoundException;

public class CartNotFoundException extends ResourceNotFoundException {

    public CartNotFoundException(String userId) {
        super("Cart", "userId", userId);
    }
}
