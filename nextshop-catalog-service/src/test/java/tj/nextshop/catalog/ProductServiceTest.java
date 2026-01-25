//package tj.nextshop.catalog;
//
//import tj.nextshop.catalog.application.port.out.CacheRepository;
//import tj.nextshop.catalog.application.port.out.EventPublisher;
//import tj.nextshop.catalog.application.port.out.ProductRepository;
//import tj.nextshop.catalog.application.service.ProductService;
//import tj.nextshop.catalog.domain.event.ProductCreatedEvent;
//import tj.nextshop.catalog.domain.event.ProductDeletedEvent;
//import tj.nextshop.catalog.domain.event.ProductUpdatedEvent;
//import tj.nextshop.catalog.domain.model.Inventory;
//import tj.nextshop.catalog.domain.model.Price;
//import tj.nextshop.catalog.domain.model.Product;
//import tj.nextshop.catalog.domain.model.ProductStatus;
//import tj.nextshop.common.exception.DuplicateResourceException;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.mockito.junit.jupiter.MockitoExtension;
//import org.springframework.test.util.ReflectionTestUtils;
//
//import java.math.BigDecimal;
//import java.time.Duration;
//import java.util.Optional;
//
//import static org.assertj.core.api.Assertions.assertThat;
//import static org.assertj.core.api.Assertions.assertThatThrownBy;
//import static org.mockito.ArgumentMatchers.any;
//import static org.mockito.ArgumentMatchers.eq;
//import static org.mockito.Mockito.*;
//
//@ExtendWith(MockitoExtension.class)
//class ProductServiceTest {
//
//    @Mock
//    private ProductRepository productRepository;
//
//    @Mock
//    private CacheRepository cacheRepository;
//
//    @Mock
//    private EventPublisher eventPublisher;
//
//    @InjectMocks
//    private ProductService productService;
//
//    private Product product;
//
//    @BeforeEach
//    void setUp() {
//        // Set @Value field manually since we are using Mockito (not Spring context)
//        ReflectionTestUtils.setField(productService, "cacheTtl", 300L);
//
//        product = Product.builder()
//                .id("prod-123")
//                .sku("SKU-123")
//                .name("Test Product")
//                .categoryId("cat-1")
//                .price(new Price(BigDecimal.TEN, "USD", null, null, null))
//                .inventory(new Inventory(10, 0, 5, true))
//                .status(ProductStatus.ACTIVE)
//                .build();
//    }
//
//    @Test
//    void createProduct_ShouldSaveAndPublishEvent() {
//        // Given
//        when(productRepository.existsBySku(product.getSku())).thenReturn(false);
//        when(productRepository.save(any(Product.class))).thenReturn(product);
//
//        // When
//        Product created = productService.createProduct(product);
//
//        // Then
//        assertThat(created).isNotNull();
//        assertThat(created.getId()).isEqualTo("prod-123");
//
//        verify(productRepository).save(any(Product.class));
//        verify(cacheRepository).save(eq("product:prod-123"), any(Product.class), any(Duration.class));
//        verify(eventPublisher).publishProductCreated(any(ProductCreatedEvent.class));
//    }
//
//    @Test
//    void createProduct_ShouldThrowException_WhenSkuExists() {
//        // Given
//        when(productRepository.existsBySku(product.getSku())).thenReturn(true);
//
//        // When/Then
//        assertThatThrownBy(() -> productService.createProduct(product))
//                .isInstanceOf(DuplicateResourceException.class)
//                .hasMessageContaining("sku");
//
//        verify(productRepository, never()).save(any());
//        verify(eventPublisher, never()).publishProductCreated(any());
//    }
//
//    @Test
//    void getProductById_ShouldReturnFromCache_WhenPresent() {
//        // Given
//        when(cacheRepository.get("product:prod-123", Product.class)).thenReturn(Optional.of(product));
//
//        // When
//        Product result = productService.getProductById("prod-123");
//
//        // Then
//        assertThat(result).isEqualTo(product);
//        verify(productRepository, never()).findById(any());
//    }
//
//    @Test
//    void getProductById_ShouldFetchFromDbAndCache_WhenCacheMiss() {
//        // Given
//        when(cacheRepository.get("product:prod-123", Product.class)).thenReturn(Optional.empty());
//        when(productRepository.findById("prod-123")).thenReturn(Optional.of(product));
//
//        // When
//        Product result = productService.getProductById("prod-123");
//
//        // Then
//        assertThat(result).isEqualTo(product);
//        verify(productRepository).findById("prod-123");
//        verify(cacheRepository).save(eq("product:prod-123"), eq(product), any(Duration.class));
//    }
//
//    @Test
//    void updateProduct_ShouldUpdateFieldsAndCache() {
//        // Given
//        Product updateRequest = Product.builder()
//                .name("Updated Name")
//                .price(product.getPrice())
//                .inventory(product.getInventory())
//                .status(ProductStatus.ACTIVE)
//                .build();
//
//        // Mock fetching existing product
//        when(cacheRepository.get("product:prod-123", Product.class)).thenReturn(Optional.empty());
//        when(productRepository.findById("prod-123")).thenReturn(Optional.of(product));
//
//        // Mock saving updated product
//        when(productRepository.save(any(Product.class))).thenAnswer(invocation -> invocation.getArgument(0));
//
//        // When
//        Product updated = productService.updateProduct("prod-123", updateRequest);
//
//        // Then
//        assertThat(updated.getName()).isEqualTo("Updated Name");
//        verify(productRepository).save(any(Product.class));
//        verify(cacheRepository).save(eq("product:prod-123"), any(Product.class), any(Duration.class));
//        verify(eventPublisher).publishProductUpdated(any(ProductUpdatedEvent.class));
//    }
//
//    @Test
//    void deleteProduct_ShouldRemoveFromDbAndCache() {
//        // Given
//        // Mock getProductById to ensure it exists before delete
//        when(cacheRepository.get("product:prod-123", Product.class)).thenReturn(Optional.of(product));
//
//        // When
//        productService.deleteProduct("prod-123");
//
//        // Then
//        verify(productRepository).deleteById("prod-123");
//        verify(cacheRepository).delete("product:prod-123");
//        verify(eventPublisher).publishProductDeleted(any(ProductDeletedEvent.class));
//    }
//}