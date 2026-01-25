package tj.nextshop.catalog.adapter.in.rest.v1;


import tj.nextshop.catalog.adapter.in.rest.dto.ProductRequest;
import tj.nextshop.catalog.adapter.in.rest.dto.ProductResponse;
import tj.nextshop.catalog.application.port.in.ProductUseCase;
import tj.nextshop.catalog.domain.model.*;
import tj.nextshop.common.dto.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
@Tag(name = "Products", description = "Product management endpoints")
public class ProductController {

    private final ProductUseCase productUseCase;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "Bearer Authentication")
    @Operation(summary = "Create a new product (Admin only)")
    public ResponseEntity<ProductResponse> createProduct(@Valid @RequestBody ProductRequest request) {
        Product product = requestToProduct(request);
        Product createdProduct = productUseCase.createProduct(product);
        return ResponseEntity.status(HttpStatus.CREATED).body(productToResponse(createdProduct));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "Bearer Authentication")
    @Operation(summary = "Update a product (Admin only)")
    public ResponseEntity<ProductResponse> updateProduct(
            @PathVariable String id,
            @Valid @RequestBody ProductRequest request) {
        Product product = requestToProduct(request);
        Product updatedProduct = productUseCase.updateProduct(id, product);
        return ResponseEntity.ok(productToResponse(updatedProduct));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get product by ID")
    public ResponseEntity<ProductResponse> getProductById(@PathVariable String id) {
        Product product = productUseCase.getProductById(id);
        productUseCase.incrementViewCount(id);
        return ResponseEntity.ok(productToResponse(product));
    }

    @GetMapping("/sku/{sku}")
    @Operation(summary = "Get product by SKU")
    public ResponseEntity<ProductResponse> getProductBySku(@PathVariable String sku) {
        Product product = productUseCase.getProductBySku(sku);
        return ResponseEntity.ok(productToResponse(product));
    }

    @GetMapping
    @Operation(summary = "Get all products")
    public ResponseEntity<PageResponse<ProductResponse>> getAllProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortOrder) {

        Sort.Direction direction = sortOrder.equalsIgnoreCase("ASC") ?
                Sort.Direction.ASC : Sort.Direction.DESC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortBy));

        Page<Product> products = productUseCase.getAllProducts(pageable);
        return ResponseEntity.ok(toPageResponse(products));
    }

    @GetMapping("/category/{categoryId}")
    @Operation(summary = "Get products by category")
    public ResponseEntity<PageResponse<ProductResponse>> getProductsByCategory(
            @PathVariable String categoryId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        Pageable pageable = PageRequest.of(page, size);
        Page<Product> products = productUseCase.getProductsByCategory(categoryId, pageable);
        return ResponseEntity.ok(toPageResponse(products));
    }

    @GetMapping("/status/{status}")
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "Bearer Authentication")
    @Operation(summary = "Get products by status (Admin only)")
    public ResponseEntity<PageResponse<ProductResponse>> getProductsByStatus(
            @PathVariable String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        Pageable pageable = PageRequest.of(page, size);
        ProductStatus productStatus = ProductStatus.valueOf(status.toUpperCase());
        Page<Product> products = productUseCase.getProductsByStatus(productStatus, pageable);
        return ResponseEntity.ok(toPageResponse(products));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "Bearer Authentication")
    @Operation(summary = "Delete a product (Admin only)")
    public ResponseEntity<String> deleteProduct(@PathVariable String id) {
        productUseCase.deleteProduct(id);
        return ResponseEntity.ok("Product deleted successfully");
    }

    private Product requestToProduct(ProductRequest request) {
        Price price = Price.builder()
                .amount(request.getPrice())
                .currency(request.getCurrency())
                .originalPrice(request.getOriginalPrice())
                .discountPercentage(request.getDiscountPercentage())
                .build();

        Inventory inventory = Inventory.builder()
                .stockQuantity(request.getStockQuantity())
                .reservedQuantity(0)
                .lowStockThreshold(request.getLowStockThreshold() != null ?
                        request.getLowStockThreshold() : 10)
                .trackInventory(request.getTrackInventory() != null ?
                        request.getTrackInventory() : true)
                .build();

        return Product.builder()
                .sku(request.getSku())
                .name(request.getName())
                .description(request.getDescription())
                .shortDescription(request.getShortDescription())
                .categoryId(request.getCategoryId())
                .tags(request.getTags())
                .price(price)
                .inventory(inventory)
                .status(ProductStatus.valueOf(request.getStatus().toUpperCase()))
                .imageUrls(request.getImageUrls())
                .attributes(request.getAttributes())
                .build();
    }

    private ProductResponse productToResponse(Product product) {
        ProductResponse.PriceDto priceDto = ProductResponse.PriceDto.builder()
                .amount(product.getPrice().getAmount())
                .currency(product.getPrice().getCurrency())
                .originalPrice(product.getPrice().getOriginalPrice())
                .discountPercentage(product.getPrice().getDiscountPercentage())
                .effectivePrice(product.getPrice().getEffectivePrice())
                .hasDiscount(product.getPrice().hasActiveDiscount())
                .build();

        ProductResponse.InventoryDto inventoryDto = ProductResponse.InventoryDto.builder()
                .stockQuantity(product.getInventory().getStockQuantity())
                .availableQuantity(product.getInventory().getAvailableQuantity())
                .inStock(product.getInventory().isInStock())
                .lowStock(product.getInventory().isLowStock())
                .trackInventory(product.getInventory().getTrackInventory())
                .build();

        return ProductResponse.builder()
                .id(product.getId())
                .sku(product.getSku())
                .name(product.getName())
                .description(product.getDescription())
                .shortDescription(product.getShortDescription())
                .categoryId(product.getCategoryId())
                .categoryName(product.getCategoryName())
                .tags(product.getTags())
                .price(priceDto)
                .inventory(inventoryDto)
                .status(product.getStatus().name())
                .imageUrls(product.getImageUrls())
                .attributes(product.getAttributes())
                .averageRating(product.getAverageRating())
                .reviewCount(product.getReviewCount())
                .viewCount(product.getViewCount())
                .createdAt(product.getCreatedAt())
                .updatedAt(product.getUpdatedAt())
                .build();
    }

    private PageResponse<ProductResponse> toPageResponse(Page<Product> page) {
        List<ProductResponse> content = page.getContent().stream()
                .map(this::productToResponse)
                .collect(Collectors.toList());

        return PageResponse.<ProductResponse>builder()
                .content(content)
                .pageNumber(page.getNumber())
                .pageSize(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .last(page.isLast())
                .first(page.isFirst())
                .build();
    }
}
