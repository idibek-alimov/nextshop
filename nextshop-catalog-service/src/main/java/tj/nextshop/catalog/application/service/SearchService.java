package tj.nextshop.catalog.application.service;


import tj.nextshop.catalog.application.port.in.SearchUseCase;
import tj.nextshop.catalog.application.port.out.ProductRepository;
import tj.nextshop.catalog.domain.model.Product;
import tj.nextshop.catalog.domain.model.ProductStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class SearchService implements SearchUseCase {

    private final ProductRepository productRepository;

    @Override
    public Page<Product> searchProducts(String query, Pageable pageable) {
        log.info("Searching products with query: {}", query);
        return productRepository.searchByName(query, ProductStatus.ACTIVE, pageable);
    }

    @Override
    public Page<Product> searchByPriceRange(BigDecimal minPrice, BigDecimal maxPrice, Pageable pageable) {
        log.info("Searching products by price range: {} - {}", minPrice, maxPrice);
        return productRepository.findByPriceRange(minPrice, maxPrice, ProductStatus.ACTIVE, pageable);
    }

    @Override
    public Page<Product> searchByTags(List<String> tags, Pageable pageable) {
        log.info("Searching products by tags: {}", tags);
        return productRepository.findByTags(tags, ProductStatus.ACTIVE, pageable);
    }

    @Override
    public Page<Product> advancedSearch(Map<String, Object> criteria, Pageable pageable) {
        log.info("Advanced search with criteria: {}", criteria);

        // This is a simplified implementation
        // In production, you would use MongoDB aggregation pipeline or Elasticsearch
        String query = (String) criteria.getOrDefault("query", "");

        if (!query.isEmpty()) {
            return searchProducts(query, pageable);
        }

        return productRepository.findByStatus(ProductStatus.ACTIVE, pageable);
    }
}
