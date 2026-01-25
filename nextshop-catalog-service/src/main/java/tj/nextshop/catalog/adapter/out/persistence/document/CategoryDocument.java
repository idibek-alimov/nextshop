package tj.nextshop.catalog.adapter.out.persistence.document;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.index.TextIndexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Document(collection = "categories")
@Data
@Builder
@AllArgsConstructor
public class CategoryDocument {

    @Id
    private String id;

    @TextIndexed(weight = 10)
    @Indexed(unique = true)
    private String name;

    @Indexed(unique = true)
    private String slug;

    @TextIndexed(weight = 5)
    private String description;

    @Indexed
    private String parentId;

    private String imageUrl;

    private Integer displayOrder;

    @Indexed
    private Boolean active;

    private List<String> childCategories;

    @CreatedDate
    private LocalDateTime createdAt;

    @LastModifiedDate
    private LocalDateTime updatedAt;

    public CategoryDocument() {
        this.active = true;
        this.displayOrder = 0;
        this.childCategories = new ArrayList<>();
    }
}