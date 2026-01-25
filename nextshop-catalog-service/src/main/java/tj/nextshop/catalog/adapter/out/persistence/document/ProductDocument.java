package tj.nextshop.catalog.adapter.out.persistence.document;


import tj.nextshop.catalog.domain.model.Inventory;
import tj.nextshop.catalog.domain.model.Price;
import tj.nextshop.catalog.domain.model.ProductStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.index.TextIndexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Document(collection = "products")
@CompoundIndex(def = "{'categoryId': 1, 'status': 1}")
@CompoundIndex(def = "{'price.amount': 1, 'status': 1}")
@Data
@Builder
@AllArgsConstructor
public class ProductDocument {

    @Id
    private String id;

    @Indexed(unique = true)
    private String sku;

    @TextIndexed(weight = 10)
    private String name;

    @TextIndexed(weight = 5)
    private String description;

    private String shortDescription;

    @Indexed
    private String categoryId;

    private String categoryName;

    @Indexed
    private List<String> tags;

    private Price price;

    private Inventory inventory;

    @Indexed
    private ProductStatus status;

    private List<String> imageUrls;

    private Map<String, String> attributes;

    private Double averageRating;

    private Integer reviewCount;

    private Integer viewCount;

    @CreatedDate
    private LocalDateTime createdAt;

    @LastModifiedDate
    private LocalDateTime updatedAt;

    private String createdBy;

    private String updatedBy;

    public ProductDocument() {
        this.tags = new ArrayList<>();
        this.imageUrls = new ArrayList<>();
        this.attributes = new HashMap<>();
        this.averageRating = 0.0;
        this.reviewCount = 0;
        this.viewCount = 0;
    }
}