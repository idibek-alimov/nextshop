package tj.nextshop.catalog.application.service;


import tj.nextshop.catalog.application.port.in.ProductUseCase;
import tj.nextshop.catalog.application.port.out.CacheRepository;
import tj.nextshop.catalog.application.port.out.EventPublisher;
import tj.nextshop.catalog.application.port.out.ProductRepository;
import tj.nextshop.catalog.domain.event.ProductCreatedEvent;
import tj.nextshop.catalog.domain.event.ProductDeletedEvent;
import tj.nextshop.catalog.domain.event.ProductUpdatedEvent;
import tj.nextshop.catalog.domain.exception.ProductNotFoundException;
import tj.nextshop.catalog.domain.model.Product;
import tj.nextshop.catalog.domain.model.ProductStatus;
import tj.nextshop.common.exception.DuplicateResourceException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductService implements ProductUseCase {

    private final ProductRepository productRepository;
    private final CacheRepository cacheRepository;
    private final EventPublisher eventPublisher;

    @Value("${cache.product.ttl:300}")
    private long cacheTtl;

    private static final String CACHE_KEY_PREFIX = "product:";

    @Override
    public Product createProduct(Product product) {
        log.info("Creating product: {}", product.getName());

        // Validate SKU uniqueness
        if (productRepository.existsBySku(product.getSku())) {
            throw new DuplicateResourceException("Product", "sku", product.getSku());
        }

        product.setCreatedAt(LocalDateTime.now());
        product.setUpdatedAt(LocalDateTime.now());

        Product savedProduct = productRepository.save(product);

        // Cache the product
        cacheProduct(savedProduct);

        // Publish event
        ProductCreatedEvent event = ProductCreatedEvent.builder()
                .productId(savedProduct.getId())
                .sku(savedProduct.getSku())
                .name(savedProduct.getName())
                .categoryId(savedProduct.getCategoryId())
                .price(savedProduct.getPrice().getAmount())
                .status(savedProduct.getStatus().name())
                .createdAt(savedProduct.getCreatedAt())
                .build();

        eventPublisher.publishProductCreated(event);

        log.info("Product created successfully: {}", savedProduct.getId());
        return savedProduct;
    }

    @Override
    public Product updateProduct(String id, Product product) {
        log.info("Updating product: {}", id);

        Product existingProduct = getProductById(id);

        // Update fields
        existingProduct.setName(product.getName());
        existingProduct.setDescription(product.getDescription());
        existingProduct.setShortDescription(product.getShortDescription());
        existingProduct.setCategoryId(product.getCategoryId());
        existingProduct.setCategoryName(product.getCategoryName());
        existingProduct.setTags(product.getTags());
        existingProduct.setPrice(product.getPrice());
        existingProduct.setInventory(product.getInventory());
        existingProduct.setStatus(product.getStatus());
        existingProduct.setImageUrls(product.getImageUrls());
        existingProduct.setAttributes(product.getAttributes());
        existingProduct.setUpdatedAt(LocalDateTime.now());

        Product updatedProduct = productRepository.save(existingProduct);

        // Update cache
        cacheProduct(updatedProduct);

        // Publish event
        ProductUpdatedEvent event = ProductUpdatedEvent.builder()
                .productId(updatedProduct.getId())
                .name(updatedProduct.getName())
                .status(updatedProduct.getStatus().name())
                .updatedAt(updatedProduct.getUpdatedAt())
                .build();

        eventPublisher.publishProductUpdated(event);

        log.info("Product updated successfully: {}", id);
        return updatedProduct;
    }

    @Override
    public Product getProductById(String id) {
        log.debug("Getting product by ID: {}", id);

        // Try cache first
        String cacheKey = CACHE_KEY_PREFIX + id;
        return cacheRepository.get(cacheKey, Product.class)
                .orElseGet(() -> {
                    Product product = productRepository.findById(id)
                            .orElseThrow(() -> new ProductNotFoundException(id));
                    cacheProduct(product);
                    return product;
                });
    }

    @Override
    public Product getProductBySku(String sku) {
        log.debug("Getting product by SKU: {}", sku);
        return productRepository.findBySku(sku)
                .orElseThrow(() -> new ProductNotFoundException("sku", sku));
    }

    @Override
    public Page<Product> getAllProducts(Pageable pageable) {
        log.debug("Getting all products, page: {}", pageable.getPageNumber());
        return productRepository.findAll(pageable);
    }

    @Override
    public Page<Product> getProductsByCategory(String categoryId, Pageable pageable) {
        log.debug("Getting products by category: {}", categoryId);
        return productRepository.findByCategoryIdAndStatus(categoryId, ProductStatus.ACTIVE, pageable);
    }

    @Override
    public Page<Product> getProductsByStatus(ProductStatus status, Pageable pageable) {
        log.debug("Getting products by status: {}", status);
        return productRepository.findByStatus(status, pageable);
    }

    @Override
    public void deleteProduct(String id) {
        log.info("Deleting product: {}", id);

        Product product = getProductById(id);
        productRepository.deleteById(id);

        // Remove from cache
        cacheRepository.delete(CACHE_KEY_PREFIX + id);

        // Publish event
        ProductDeletedEvent event = ProductDeletedEvent.builder()
                .productId(id)
                .sku(product.getSku())
                .deletedAt(LocalDateTime.now())
                .build();

        eventPublisher.publishProductDeleted(event);

        log.info("Product deleted successfully: {}", id);
    }

    @Override
    public void incrementViewCount(String id) {
        Product product = getProductById(id);
        product.setViewCount(product.getViewCount() + 1);
        productRepository.save(product);
        cacheProduct(product);
    }

    private void cacheProduct(Product product) {
        String cacheKey = CACHE_KEY_PREFIX + product.getId();
        cacheRepository.save(cacheKey, product, Duration.ofSeconds(cacheTtl));
    }
}