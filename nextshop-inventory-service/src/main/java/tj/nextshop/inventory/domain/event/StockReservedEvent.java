package tj.nextshop.inventory.domain.event;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StockReservedEvent {
    private String reservationId;
    private String orderId;
    private String productId;
    private Integer quantity;
    private LocalDateTime reservedAt;
    private String eventType = "STOCK_RESERVED";
}