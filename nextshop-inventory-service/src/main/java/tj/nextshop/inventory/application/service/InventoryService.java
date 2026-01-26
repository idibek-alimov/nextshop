package tj.nextshop.inventory.application.service;


import tj.nextshop.inventory.adapter.out.persistence.entity.OutboxEntity;
import tj.nextshop.inventory.application.port.in.InventoryUseCase;
import tj.nextshop.inventory.application.port.out.CacheRepository;
import tj.nextshop.inventory.application.port.out.InventoryRepository;
import tj.nextshop.inventory.application.port.out.OutboxRepository;
import tj.nextshop.inventory.domain.event.StockUpdatedEvent;
import tj.nextshop.inventory.domain.exception.InventoryNotFoundException;
import tj.nextshop.inventory.domain.model.Inventory;
import tj.nextshop.common.util.JsonUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class InventoryService implements InventoryUseCase {

    private final InventoryRepository inventoryRepository;
    private final OutboxRepository outboxRepository;
    private final CacheRepository cacheRepository;

    @Value("${cache.stock.ttl:60}")
    private long cacheTtl;

    private static final String CACHE_KEY_PREFIX = "stock:";

    @Override
    @Transactional
    public Inventory createInventory(String productId, String productSku, Integer initialQuantity) {
        log.info("Creating inventory for product: {}", productId);

        if (inventoryRepository.existsByProductId(productId)) {
            log.warn("Inventory already exists for product: {}", productId);
            return inventoryRepository.findByProductId(productId).get();
        }

        Inventory inventory = Inventory.builder()
                .productId(productId)
                .productSku(productSku)
                .quantity(initialQuantity)
                .reservedQuantity(0)
                .availableQuantity(initialQuantity)
                .lowStockThreshold(10)
                .version(0L)
                .lastRestockedAt(LocalDateTime.now())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        inventory = inventoryRepository.save(inventory);
        cacheInventory(inventory);

        // Save to outbox
        saveToOutbox(inventory, "STOCK_CREATED");

        log.info("Inventory created for product: {}", productId);
        return inventory;
    }

    @Override
    public Inventory getInventoryByProductId(String productId) {
        log.debug("Getting inventory for product: {}", productId);

        String cacheKey = CACHE_KEY_PREFIX + productId;
        return cacheRepository.get(cacheKey, Inventory.class)
                .orElseGet(() -> {
                    Inventory inventory = inventoryRepository.findByProductId(productId)
                            .orElseThrow(() -> new InventoryNotFoundException(productId));
                    cacheInventory(inventory);
                    return inventory;
                });
    }

    @Override
    @Transactional
    public Inventory updateStock(String productId, Integer quantity) {
        log.info("Updating stock for product: {}, quantity: {}", productId, quantity);

        Inventory inventory = inventoryRepository.findByProductIdWithLock(productId)
                .orElseThrow(() -> new InventoryNotFoundException(productId));

        inventory.setQuantity(quantity);
        inventory.setAvailableQuantity(quantity - inventory.getReservedQuantity());
        inventory.setUpdatedAt(LocalDateTime.now());

        inventory = inventoryRepository.save(inventory);
        cacheInventory(inventory);

        // Save to outbox
        saveToOutbox(inventory, "STOCK_UPDATED");

        log.info("Stock updated for product: {}", productId);
        return inventory;
    }

    @Override
    @Transactional
    public Inventory restockProduct(String productId, Integer quantity) {
        log.info("Restocking product: {}, quantity: {}", productId, quantity);

        Inventory inventory = inventoryRepository.findByProductIdWithLock(productId)
                .orElseThrow(() -> new InventoryNotFoundException(productId));

        inventory.setQuantity(inventory.getQuantity() + quantity);
        inventory.setAvailableQuantity(inventory.getQuantity() - inventory.getReservedQuantity());
        inventory.setLastRestockedAt(LocalDateTime.now());
        inventory.setUpdatedAt(LocalDateTime.now());

        inventory = inventoryRepository.save(inventory);
        cacheInventory(inventory);

        // Save to outbox
        saveToOutbox(inventory, "STOCK_RESTOCKED");

        log.info("Product restocked: {}", productId);
        return inventory;
    }

    @Override
    public List<Inventory> checkAvailability(List<String> productIds) {
        log.debug("Checking availability for {} products", productIds.size());
        return inventoryRepository.findAllByProductIds(productIds);
    }

    @Override
    public List<Inventory> getLowStockItems() {
        log.debug("Getting low stock items");
        return inventoryRepository.findLowStockItems();
    }

    private void cacheInventory(Inventory inventory) {
        String cacheKey = CACHE_KEY_PREFIX + inventory.getProductId();
        cacheRepository.save(cacheKey, inventory, Duration.ofSeconds(cacheTtl));
    }

    private void saveToOutbox(Inventory inventory, String eventType) {
        StockUpdatedEvent event = StockUpdatedEvent.builder()
                .productId(inventory.getProductId())
                .totalQuantity(inventory.getQuantity())
                .availableQuantity(inventory.getAvailableQuantity())
                .reservedQuantity(inventory.getReservedQuantity())
                .updatedAt(inventory.getUpdatedAt())
                .build();

        OutboxEntity outboxEntity = OutboxEntity.builder()
                .aggregateId(inventory.getProductId())
                .aggregateType("INVENTORY")
                .eventType(eventType)
                .payload(JsonUtil.toJson(event))
                .createdAt(LocalDateTime.now())
                .status("PENDING")
                .retryCount(0)
                .build();

        outboxRepository.save(outboxEntity);
    }
}
