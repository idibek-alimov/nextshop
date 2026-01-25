package tj.nextshop.catalog.adapter.in.rest.v1;


import tj.nextshop.catalog.adapter.in.rest.dto.ProductResponse;
import tj.nextshop.catalog.adapter.in.rest.dto.SearchCriteria;
import tj.nextshop.catalog.application.port.in.SearchUseCase;
import tj.nextshop.catalog.domain.model.Product;
import tj.nextshop.common.dto.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/search")
@RequiredArgsConstructor
@Tag(name = "Search", description = "Product search endpoints")
public class SearchController {

    private final SearchUseCase searchUseCase;

    @GetMapping
    @Operation(summary = "Search products by query")
    public ResponseEntity<PageResponse<ProductResponse>> searchProducts(
            @RequestParam String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        Pageable pageable = PageRequest.of(page, size);
        Page<Product> products = searchUseCase.searchProducts(q, pageable);
        return ResponseEntity.ok(toPageResponse(products));
    }

    @GetMapping("/price-range")
    @Operation(summary = "Search products by price range")
    public ResponseEntity<PageResponse<ProductResponse>> searchByPriceRange(
            @RequestParam BigDecimal minPrice,
            @RequestParam BigDecimal maxPrice,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        Pageable pageable = PageRequest.of(page, size);
        Page<Product> products = searchUseCase.searchByPriceRange(minPrice, maxPrice, pageable);
        return ResponseEntity.ok(toPageResponse(products));
    }

    @GetMapping("/tags")
    @Operation(summary = "Search products by tags")
    public ResponseEntity<PageResponse<ProductResponse>> searchByTags(
            @RequestParam List<String> tags,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        Pageable pageable = PageRequest.of(page, size);
        Page<Product> products = searchUseCase.searchByTags(tags, pageable);
        return ResponseEntity.ok(toPageResponse(products));
    }

    @PostMapping("/advanced")
    @Operation(summary = "Advanced search with multiple criteria")
    public ResponseEntity<PageResponse<ProductResponse>> advancedSearch(
            @RequestBody SearchCriteria criteria,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        Sort sort = Sort.unsorted();
        if (criteria.getSortBy() != null) {
            Sort.Direction direction = "DESC".equalsIgnoreCase(criteria.getSortOrder()) ?
                    Sort.Direction.DESC : Sort.Direction.ASC;
            sort = Sort.by(direction, criteria.getSortBy());
        }

        Pageable pageable = PageRequest.of(page, size, sort);

        Map<String, Object> searchCriteria = new HashMap<>();
        if (criteria.getQuery() != null) searchCriteria.put("query", criteria.getQuery());
        if (criteria.getCategoryId() != null) searchCriteria.put("categoryId", criteria.getCategoryId());
        if (criteria.getMinPrice() != null) searchCriteria.put("minPrice", criteria.getMinPrice());
        if (criteria.getMaxPrice() != null) searchCriteria.put("maxPrice", criteria.getMaxPrice());
        if (criteria.getTags() != null) searchCriteria.put("tags", criteria.getTags());

        Page<Product> products = searchUseCase.advancedSearch(searchCriteria, pageable);
        return ResponseEntity.ok(toPageResponse(products));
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
}