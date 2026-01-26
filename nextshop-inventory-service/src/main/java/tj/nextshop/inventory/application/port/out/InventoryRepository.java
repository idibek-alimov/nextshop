package tj.nextshop.inventory.application.port.out;


import tj.nextshop.inventory.domain.model.Inventory;

import java.util.List;
import java.util.Optional;

public interface InventoryRepository {

    Inventory save(Inventory inventory);

    Optional<Inventory> findByProductId(String productId);

    Optional<Inventory> findByProductIdWithLock(String productId);

    boolean existsByProductId(String productId);

    List<Inventory> findLowStockItems();

    List<Inventory> findAllByProductIds(List<String> productIds);
}