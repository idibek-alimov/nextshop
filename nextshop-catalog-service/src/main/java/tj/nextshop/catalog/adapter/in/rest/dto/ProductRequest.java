package tj.nextshop.catalog.adapter.in.rest.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductRequest {

    @NotBlank(message = "SKU is required")
    private String sku;

    @NotBlank(message = "Product name is required")
    @Size(min = 3, max = 200)
    private String name;

    @NotBlank(message = "Description is required")
    private String description;

    private String shortDescription;

    @NotBlank(message = "Category ID is required")
    private String categoryId;

    private List<String> tags;

    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.01")
    private BigDecimal price;

    @NotBlank(message = "Currency is required")
    private String currency;

    private BigDecimal originalPrice;
    private Integer discountPercentage;

    @NotNull(message = "Stock quantity is required")
    @Min(0)
    private Integer stockQuantity;

    @Min(0)
    private Integer lowStockThreshold;

    private Boolean trackInventory;

    @NotBlank(message = "Status is required")
    private String status;

    private List<String> imageUrls;

    private Map<String, String> attributes;
}