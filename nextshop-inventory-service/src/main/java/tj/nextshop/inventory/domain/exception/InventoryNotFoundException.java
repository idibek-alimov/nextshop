package tj.nextshop.inventory.domain.exception;


import tj.nextshop.common.exception.ResourceNotFoundException;

public class InventoryNotFoundException extends ResourceNotFoundException {

    public InventoryNotFoundException(String productId) {
        super("Inventory", "productId", productId);
    }
}