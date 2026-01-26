package tj.nextshop.inventory.adapter.out.persistence;


import tj.nextshop.inventory.adapter.out.persistence.entity.InventoryEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface InventoryJpaRepository extends JpaRepository<InventoryEntity, Long> {

    Optional<InventoryEntity> findByProductId(String productId);

    @Lock(LockModeType.OPTIMISTIC)
    @Query("SELECT i FROM InventoryEntity i WHERE i.productId = :productId")
    Optional<InventoryEntity> findByProductIdWithLock(@Param("productId") String productId);

    boolean existsByProductId(String productId);

    @Query("SELECT i FROM InventoryEntity i WHERE (i.quantity - i.reservedQuantity) <= i.lowStockThreshold")
    List<InventoryEntity> findLowStockItems();

    @Query("SELECT i FROM InventoryEntity i WHERE i.productId IN :productIds")
    List<InventoryEntity> findAllByProductIds(@Param("productIds") List<String> productIds);
}
