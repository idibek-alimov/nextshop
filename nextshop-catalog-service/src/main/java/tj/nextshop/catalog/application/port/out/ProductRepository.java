package tj.nextshop.catalog.application.port.out;


import tj.nextshop.catalog.domain.model.Product;
import tj.nextshop.catalog.domain.model.ProductStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface ProductRepository {

    Product save(Product product);

    Optional<Product> findById(String id);

    Optional<Product> findBySku(String sku);

    Page<Product> findAll(Pageable pageable);

    Page<Product> findByStatus(ProductStatus status, Pageable pageable);

    Page<Product> findByCategoryId(String categoryId, Pageable pageable);

    Page<Product> findByCategoryIdAndStatus(String categoryId, ProductStatus status, Pageable pageable);

    Page<Product> findByPriceRange(BigDecimal minPrice, BigDecimal maxPrice, ProductStatus status, Pageable pageable);

    Page<Product> searchByName(String searchTerm, ProductStatus status, Pageable pageable);

    Page<Product> findByTags(List<String> tags, ProductStatus status, Pageable pageable);

    long countByCategoryId(String categoryId);

    boolean existsBySku(String sku);

    void deleteById(String id);
}
