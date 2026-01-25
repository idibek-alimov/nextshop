package tj.nextshop.catalog.domain.model;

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
public class Price {
    private BigDecimal amount;
    private String currency;
    private BigDecimal originalPrice;
    private Integer discountPercentage;
    private LocalDateTime discountValidUntil;

    public BigDecimal getEffectivePrice() {
        if (discountPercentage != null && discountPercentage > 0) {
            if (discountValidUntil == null || discountValidUntil.isAfter(LocalDateTime.now())) {
                return amount.multiply(BigDecimal.valueOf(100 - discountPercentage))
                        .divide(BigDecimal.valueOf(100));
            }
        }
        return amount;
    }

    public boolean hasActiveDiscount() {
        return discountPercentage != null && discountPercentage > 0 &&
                (discountValidUntil == null || discountValidUntil.isAfter(LocalDateTime.now()));
    }
}
