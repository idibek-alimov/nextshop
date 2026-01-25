package tj.nextshop.catalog.domain.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductDeletedEvent {
    private String productId;
    private String sku;
    private LocalDateTime deletedAt;
    private String eventType = "PRODUCT_DELETED";
}