package tj.nextshop.catalog.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Data
@Builder
@AllArgsConstructor
public class Product {
    private String id;
    private String sku;
    private String name;
    private String description;
    private String shortDescription;
    private String categoryId;
    private String categoryName;
    private List<String> tags;
    private Price price;
    private Inventory inventory;
    private ProductStatus status;
    private List<String> imageUrls;
    private Map<String, String> attributes;
    private Double averageRating;
    private Integer reviewCount;
    private Integer viewCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String createdBy;
    private String updatedBy;

    public Product() {
        this.tags = new ArrayList<>();
        this.imageUrls = new ArrayList<>();
        this.attributes = new HashMap<>();
        this.averageRating = 0.0;
        this.reviewCount = 0;
        this.viewCount = 0;
    }
}
