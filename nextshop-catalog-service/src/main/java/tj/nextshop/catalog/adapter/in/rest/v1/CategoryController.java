package tj.nextshop.catalog.adapter.in.rest.v1;


import tj.nextshop.catalog.adapter.in.rest.dto.CategoryRequest;
import tj.nextshop.catalog.adapter.in.rest.dto.CategoryResponse;
import tj.nextshop.catalog.application.port.in.CategoryUseCase;
import tj.nextshop.catalog.application.port.out.ProductRepository;
import tj.nextshop.catalog.domain.model.Category;
import tj.nextshop.common.dto.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/categories")
@RequiredArgsConstructor
@Tag(name = "Categories", description = "Category management endpoints")
public class CategoryController {

    private final CategoryUseCase categoryUseCase;
    private final ProductRepository productRepository;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "Bearer Authentication")
    @Operation(summary = "Create a new category (Admin only)")
    public ResponseEntity<CategoryResponse> createCategory(@Valid @RequestBody CategoryRequest request) {
        Category category = requestToCategory(request);
        Category createdCategory = categoryUseCase.createCategory(category);
        return ResponseEntity.status(HttpStatus.CREATED).body(categoryToResponse(createdCategory));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "Bearer Authentication")
    @Operation(summary = "Update a category (Admin only)")
    public ResponseEntity<CategoryResponse> updateCategory(
            @PathVariable String id,
            @Valid @RequestBody CategoryRequest request) {
        Category category = requestToCategory(request);
        Category updatedCategory = categoryUseCase.updateCategory(id, category);
        return ResponseEntity.ok(categoryToResponse(updatedCategory));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get category by ID")
    public ResponseEntity<CategoryResponse> getCategoryById(@PathVariable String id) {
        Category category = categoryUseCase.getCategoryById(id);
        return ResponseEntity.ok(categoryToResponse(category));
    }

    @GetMapping("/slug/{slug}")
    @Operation(summary = "Get category by slug")
    public ResponseEntity<CategoryResponse> getCategoryBySlug(@PathVariable String slug) {
        Category category = categoryUseCase.getCategoryBySlug(slug);
        return ResponseEntity.ok(categoryToResponse(category));
    }

    @GetMapping("/root")
    @Operation(summary = "Get root categories")
    public ResponseEntity<List<CategoryResponse>> getRootCategories() {
        List<Category> categories = categoryUseCase.getRootCategories();
        List<CategoryResponse> response = categories.stream()
                .map(this::categoryToResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}/children")
    @Operation(summary = "Get child categories")
    public ResponseEntity<List<CategoryResponse>> getChildCategories(@PathVariable String id) {
        List<Category> categories = categoryUseCase.getChildCategories(id);
        List<CategoryResponse> response = categories.stream()
                .map(this::categoryToResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(response);
    }

    @GetMapping
    @Operation(summary = "Get all categories")
    public ResponseEntity<PageResponse<CategoryResponse>> getAllCategories(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        Pageable pageable = PageRequest.of(page, size);
        Page<Category> categories = categoryUseCase.getAllCategories(pageable);

        List<CategoryResponse> content = categories.getContent().stream()
                .map(this::categoryToResponse)
                .collect(Collectors.toList());

        PageResponse<CategoryResponse> response = PageResponse.<CategoryResponse>builder()
                .content(content)
                .pageNumber(categories.getNumber())
                .pageSize(categories.getSize())
                .totalElements(categories.getTotalElements())
                .totalPages(categories.getTotalPages())
                .last(categories.isLast())
                .first(categories.isFirst())
                .build();

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "Bearer Authentication")
    @Operation(summary = "Delete a category (Admin only)")
    public ResponseEntity<String> deleteCategory(@PathVariable String id) {
        categoryUseCase.deleteCategory(id);
        return ResponseEntity.ok("Category deleted successfully");
    }

    private Category requestToCategory(CategoryRequest request) {
        return Category.builder()
                .name(request.getName())
                .slug(request.getSlug())
                .description(request.getDescription())
                .parentId(request.getParentId())
                .imageUrl(request.getImageUrl())
                .displayOrder(request.getDisplayOrder() != null ? request.getDisplayOrder() : 0)
                .active(request.getActive() != null ? request.getActive() : true)
                .build();
    }

    private CategoryResponse categoryToResponse(Category category) {
        long productCount = productRepository.countByCategoryId(category.getId());

        return CategoryResponse.builder()
                .id(category.getId())
                .name(category.getName())
                .slug(category.getSlug())
                .description(category.getDescription())
                .parentId(category.getParentId())
                .imageUrl(category.getImageUrl())
                .displayOrder(category.getDisplayOrder())
                .active(category.getActive())
                .childCategories(category.getChildCategories())
                .productCount((int) productCount)
                .createdAt(category.getCreatedAt())
                .updatedAt(category.getUpdatedAt())
                .build();
    }
}