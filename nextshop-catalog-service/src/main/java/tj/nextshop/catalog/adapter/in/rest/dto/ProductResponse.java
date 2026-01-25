package tj.nextshop.catalog.adapter.in.rest.dto;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductResponse {
    private String id;
    private String sku;
    private String name;
    private String description;
    private String shortDescription;
    private String categoryId;
    private String categoryName;
    private List<String> tags;
    private PriceDto price;
    private InventoryDto inventory;
    private String status;
    private List<String> imageUrls;
    private Map<String, String> attributes;
    private Double averageRating;
    private Integer reviewCount;
    private Integer viewCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PriceDto {
        private BigDecimal amount;
        private String currency;
        private BigDecimal originalPrice;
        private Integer discountPercentage;
        private BigDecimal effectivePrice;
        private Boolean hasDiscount;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class InventoryDto {
        private Integer stockQuantity;
        private Integer availableQuantity;
        private Boolean inStock;
        private Boolean lowStock;
        private Boolean trackInventory;
    }
}