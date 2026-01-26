package tj.nextshop.inventory.adapter.in.messaging;


import tj.nextshop.inventory.application.port.in.InventoryUseCase;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class CatalogEventConsumer {

    private final InventoryUseCase inventoryUseCase;
    private final ObjectMapper objectMapper;

    @KafkaListener(
            topics = "catalog-events",
            groupId = "inventory-service-catalog-group",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void consumeCatalogEvent(String message, Acknowledgment acknowledgment) {
        try {
            log.info("Received catalog event: {}", message);

            JsonNode event = objectMapper.readTree(message);
            String eventType = event.get("eventType").asText();

            if ("PRODUCT_CREATED".equals(eventType)) {
                String productId = event.get("productId").asText();
                String sku = event.get("sku").asText();

                // Create inventory record with 0 initial stock
                inventoryUseCase.createInventory(productId, sku, 0);
                log.info("Inventory created for product: {}", productId);
            }

            acknowledgment.acknowledge();
        } catch (Exception e) {
            log.error("Error processing catalog event", e);
            // Don't acknowledge - will be retried
        }
    }
}