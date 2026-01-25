package tj.nextshop.catalog.adapter.out.persistence;


import tj.nextshop.catalog.adapter.out.persistence.document.ProductDocument;
import tj.nextshop.catalog.application.port.out.ProductRepository;
import tj.nextshop.catalog.domain.model.Product;
import tj.nextshop.catalog.domain.model.ProductStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class ProductPersistenceAdapter implements ProductRepository {

    private final ProductMongoRepository mongoRepository;
    private final ProductMapper mapper;

    @Override
    public Product save(Product product) {
        ProductDocument document = mapper.toDocument(product);
        document = mongoRepository.save(document);
        return mapper.toDomain(document);
    }

    @Override
    public Optional<Product> findById(String id) {
        return mongoRepository.findById(id)
                .map(mapper::toDomain);
    }

    @Override
    public Optional<Product> findBySku(String sku) {
        return mongoRepository.findBySku(sku)
                .map(mapper::toDomain);
    }

    @Override
    public Page<Product> findAll(Pageable pageable) {
        return mongoRepository.findAll(pageable)
                .map(mapper::toDomain);
    }

    @Override
    public Page<Product> findByStatus(ProductStatus status, Pageable pageable) {
        return mongoRepository.findByStatus(status, pageable)
                .map(mapper::toDomain);
    }

    @Override
    public Page<Product> findByCategoryId(String categoryId, Pageable pageable) {
        return mongoRepository.findByCategoryId(categoryId, pageable)
                .map(mapper::toDomain);
    }

    @Override
    public Page<Product> findByCategoryIdAndStatus(String categoryId, ProductStatus status, Pageable pageable) {
        return mongoRepository.findByCategoryIdAndStatus(categoryId, status, pageable)
                .map(mapper::toDomain);
    }

    @Override
    public Page<Product> findByPriceRange(BigDecimal minPrice, BigDecimal maxPrice, ProductStatus status, Pageable pageable) {
        return mongoRepository.findByPriceRangeAndStatus(minPrice, maxPrice, status, pageable)
                .map(mapper::toDomain);
    }

    @Override
    public Page<Product> searchByName(String searchTerm, ProductStatus status, Pageable pageable) {
        return mongoRepository.searchByNameAndStatus(searchTerm, status, pageable)
                .map(mapper::toDomain);
    }

    @Override
    public Page<Product> findByTags(List<String> tags, ProductStatus status, Pageable pageable) {
        return mongoRepository.findByTagsAndStatus(tags, status, pageable)
                .map(mapper::toDomain);
    }

    @Override
    public long countByCategoryId(String categoryId) {
        return mongoRepository.countByCategoryId(categoryId);
    }

    @Override
    public boolean existsBySku(String sku) {
        return mongoRepository.existsBySku(sku);
    }

    @Override
    public void deleteById(String id) {
        mongoRepository.deleteById(id);
    }
}