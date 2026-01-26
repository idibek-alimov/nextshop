package tj.nextshop.inventory.application.port.in;


import tj.nextshop.inventory.domain.model.Inventory;

import java.util.List;

public interface InventoryUseCase {

    Inventory createInventory(String productId, String productSku, Integer initialQuantity);

    Inventory getInventoryByProductId(String productId);

    Inventory updateStock(String productId, Integer quantity);

    Inventory restockProduct(String productId, Integer quantity);

    List<Inventory> checkAvailability(List<String> productIds);

    List<Inventory> getLowStockItems();
}