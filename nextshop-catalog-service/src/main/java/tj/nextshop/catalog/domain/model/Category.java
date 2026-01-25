package tj.nextshop.catalog.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
public class Category {
    private String id;
    private String name;
    private String slug;
    private String description;
    private String parentId;
    private String imageUrl;
    private Integer displayOrder;
    private Boolean active;
    private List<String> childCategories;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Category() {
        this.active = true;
        this.displayOrder = 0;
        this.childCategories = new ArrayList<>();
    }

    public boolean isRootCategory() {
        return parentId == null || parentId.isEmpty();
    }
}
