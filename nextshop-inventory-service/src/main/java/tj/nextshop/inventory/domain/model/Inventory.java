package tj.nextshop.inventory.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Inventory {
    private Long id;
    private String productId;
    private String productSku;
    private Integer quantity;
    private Integer reservedQuantity;
    private Integer availableQuantity;
    private Integer lowStockThreshold;
    private Long version;
    private LocalDateTime lastRestockedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public boolean canReserve(Integer requestedQuantity) {
        return availableQuantity != null && availableQuantity >= requestedQuantity;
    }

    public boolean isLowStock() {
        return availableQuantity != null &&
                lowStockThreshold != null &&
                availableQuantity <= lowStockThreshold;
    }

    public void reserve(Integer quantity) {
        if (!canReserve(quantity)) {
            throw new IllegalStateException("Insufficient stock to reserve");
        }
        this.reservedQuantity += quantity;
        this.availableQuantity = this.quantity - this.reservedQuantity;
    }

    public void release(Integer quantity) {
        if (this.reservedQuantity < quantity) {
            throw new IllegalStateException("Cannot release more than reserved");
        }
        this.reservedQuantity -= quantity;
        this.availableQuantity = this.quantity - this.reservedQuantity;
    }

    public void confirm(Integer quantity) {
        if (this.reservedQuantity < quantity) {
            throw new IllegalStateException("Cannot confirm more than reserved");
        }
        this.quantity -= quantity;
        this.reservedQuantity -= quantity;
        this.availableQuantity = this.quantity - this.reservedQuantity;
    }
}