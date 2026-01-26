package tj.nextshop.cart.domain.event;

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
public class CartUpdatedEvent {
    private String userId;
    private Integer totalItems;
    private BigDecimal totalPrice;
    private String action;  // ITEM_ADDED, ITEM_REMOVED, ITEM_UPDATED, CART_CLEARED
    private String productId;
    private LocalDateTime updatedAt;
    private String eventType = "CART_UPDATED";
}