package tj.nextshop.catalog.adapter.out.persistence;


import tj.nextshop.catalog.adapter.out.persistence.document.ProductDocument;
import tj.nextshop.catalog.domain.model.ProductStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface ProductMongoRepository extends MongoRepository<ProductDocument, String> {

    Optional<ProductDocument> findBySku(String sku);

    Page<ProductDocument> findByStatus(ProductStatus status, Pageable pageable);

    Page<ProductDocument> findByCategoryId(String categoryId, Pageable pageable);

    Page<ProductDocument> findByCategoryIdAndStatus(String categoryId, ProductStatus status, Pageable pageable);

    @Query("{ 'price.amount': { $gte: ?0, $lte: ?1 }, 'status': ?2 }")
    Page<ProductDocument> findByPriceRangeAndStatus(
            BigDecimal minPrice, BigDecimal maxPrice, ProductStatus status, Pageable pageable);

    @Query("{ '$text': { '$search': ?0 }, 'status': ?1 }")
    Page<ProductDocument> searchByNameAndStatus(String searchTerm, ProductStatus status, Pageable pageable);

    @Query("{ 'tags': { $in: ?0 }, 'status': ?1 }")
    Page<ProductDocument> findByTagsAndStatus(List<String> tags, ProductStatus status, Pageable pageable);

    long countByCategoryId(String categoryId);

    boolean existsBySku(String sku);
}