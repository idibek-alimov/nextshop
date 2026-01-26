//package tj.nextshop.cart;
//
//import tj.nextshop.cart.application.port.in.CartUseCase;
//import tj.nextshop.cart.domain.model.Cart;
//import tj.nextshop.cart.domain.model.CartItem;
//import org.junit.jupiter.api.Test;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.test.context.SpringBootTest;
//import org.springframework.test.context.DynamicPropertyRegistry;
//import org.springframework.test.context.DynamicPropertySource;
//import org.testcontainers.containers.GenericContainer;
//import org.testcontainers.junit.jupiter.Container;
//import org.testcontainers.junit.jupiter.Testcontainers;
//import org.testcontainers.utility.DockerImageName;
//
//import java.math.BigDecimal;
//import java.time.LocalDateTime;
//
//import static org.assertj.core.api.Assertions.assertThat;
//
//@SpringBootTest
//@Testcontainers
//class CartServiceTest {
//
//    @Container
//    static GenericContainer<?> redis = new GenericContainer<>(DockerImageName.parse("redis:7-alpine"))
//            .withExposedPorts(6379);
//
//    @DynamicPropertySource
//    static void setProperties(DynamicPropertyRegistry registry) {
//        registry.add("spring.data.redis.host", redis::getHost);
//        registry.add("spring.data.redis.port", redis::getFirstMappedPort);
//        registry.add("eureka.client.enabled", () -> false);
//    }
//
//    @Autowired
//    private CartUseCase cartUseCase;
//
//    @Test
//    void shouldAddItemToCart() {
//        String userId = "test-user-" + System.currentTimeMillis();
//
//        CartItem item = CartItem.builder()
//                .productId("product-1")
//                .productName("Test Product")
//                .productSku("SKU-001")
//                .price(new BigDecimal("99.99"))
//                .quantity(1)
//                .addedAt(LocalDateTime.now())
//                .build();
//
//        Cart cart = cartUseCase.addItem(userId, item);
//
//        assertThat(cart).isNotNull();
//        assertThat(cart.getTotalItems()).isEqualTo(1);
//        assertThat(cart.getTotalPrice()).isEqualByComparingTo("99.99");
//    }
//
//    @Test
//    void shouldUpdateItemQuantity() {
//        String userId = "test-user-" + System.currentTimeMillis();
//
//        CartItem item = CartItem.builder()
//                .productId("product-2")
//                .productName("Test Product 2")
//                .productSku("SKU-002")
//                .price(new BigDecimal("50.00"))
//                .quantity(1)
//                .build();
//
//        cartUseCase.addItem(userId, item);
//        Cart updatedCart = cartUseCase.updateItemQuantity(userId, "product-2", 3);
//
//        assertThat(updatedCart.getTotalItems()).isEqualTo(3);
//        assertThat(updatedCart.getTotalPrice()).isEqualByComparingTo("150.00");
//    }
//
//    @Test
//    void shouldRemoveItemFromCart() {
//        String userId = "test-user-" + System.currentTimeMillis();
//
//        CartItem item = CartItem.builder()
//                .productId("product-3")
//                .productName("Test Product 3")
//                .productSku("SKU-003")
//                .price(new BigDecimal("25.00"))
//                .quantity(2)
//                .build();
//
//        cartUseCase.addItem(userId, item);
//        Cart cart = cartUseCase.removeItem(userId, "product-3");
//
//        assertThat(cart.isEmpty()).isTrue();
//    }
//}
