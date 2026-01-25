package tj.nextshop.catalog.domain.model;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Inventory {
    private Integer stockQuantity;
    private Integer reservedQuantity;
    private Integer lowStockThreshold;
    private Boolean trackInventory;

    public Integer getAvailableQuantity() {
        if (!Boolean.TRUE.equals(trackInventory)) {
            return Integer.MAX_VALUE;
        }
        return Math.max(0, stockQuantity - reservedQuantity);
    }

    public boolean isInStock() {
        return getAvailableQuantity() > 0;
    }

    public boolean isLowStock() {
        return trackInventory && stockQuantity <= lowStockThreshold;
    }
}