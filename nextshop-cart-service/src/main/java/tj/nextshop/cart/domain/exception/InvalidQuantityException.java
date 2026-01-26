package tj.nextshop.cart.domain.exception;

import tj.nextshop.common.constants.ErrorCodes;
import tj.nextshop.common.exception.BusinessException;

public class InvalidQuantityException extends BusinessException {

    public InvalidQuantityException(Integer quantity) {
        super(ErrorCodes.INVALID_REQUEST,
                String.format("Invalid quantity: %d. Quantity must be between 1 and 999", quantity));
    }
}
