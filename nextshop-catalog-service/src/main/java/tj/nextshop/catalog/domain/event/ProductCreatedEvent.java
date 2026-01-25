package tj.nextshop.catalog.domain.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductCreatedEvent {
    private String productId;
    private String sku;
    private String name;
    private String categoryId;
    private BigDecimal price;
    private String status;
    private LocalDateTime createdAt;
    private String eventType = "PRODUCT_CREATED";
}
