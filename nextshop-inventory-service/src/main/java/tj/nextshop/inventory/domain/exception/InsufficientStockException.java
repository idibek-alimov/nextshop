package tj.nextshop.inventory.domain.exception;


import tj.nextshop.common.constants.ErrorCodes;
import tj.nextshop.common.exception.BusinessException;

public class InsufficientStockException extends BusinessException {

    public InsufficientStockException(String productId, Integer requested, Integer available) {
        super(ErrorCodes.INVALID_REQUEST,
                String.format("Insufficient stock for product %s. Requested: %d, Available: %d",
                        productId, requested, available));
    }
}