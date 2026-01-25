package tj.nextshop.catalog.adapter.in.rest.dto;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CategoryResponse {
    private String id;
    private String name;
    private String slug;
    private String description;
    private String parentId;
    private String imageUrl;
    private Integer displayOrder;
    private Boolean active;
    private List<String> childCategories;
    private Integer productCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}