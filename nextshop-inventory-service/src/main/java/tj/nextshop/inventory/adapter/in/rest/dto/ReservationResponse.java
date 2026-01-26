package tj.nextshop.inventory.adapter.in.rest.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReservationResponse {
    private String reservationId;
    private String orderId;
    private String productId;
    private Integer quantity;
    private String status;
    private LocalDateTime expiresAt;
    private LocalDateTime createdAt;
}
