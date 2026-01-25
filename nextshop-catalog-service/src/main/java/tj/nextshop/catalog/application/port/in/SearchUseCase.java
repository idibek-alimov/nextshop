package tj.nextshop.catalog.application.port.in;


import tj.nextshop.catalog.domain.model.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public interface SearchUseCase {

    Page<Product> searchProducts(String query, Pageable pageable);

    Page<Product> searchByPriceRange(BigDecimal minPrice, BigDecimal maxPrice, Pageable pageable);

    Page<Product> searchByTags(List<String> tags, Pageable pageable);

    Page<Product> advancedSearch(Map<String, Object> criteria, Pageable pageable);
}