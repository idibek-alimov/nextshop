package tj.nextshop.catalog.adapter.in.rest.dto;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CategoryRequest {

    @NotBlank(message = "Category name is required")
    @Size(min = 2, max = 100)
    private String name;

    @NotBlank(message = "Slug is required")
    @Size(min = 2, max = 100)
    private String slug;

    private String description;

    private String parentId;

    private String imageUrl;

    private Integer displayOrder;

    private Boolean active;
}
