//package tj.nextshop.inventory;
//
//
//import tj.nextshop.inventory.application.port.in.InventoryUseCase;
//import tj.nextshop.inventory.application.port.in.StockReservationUseCase;
//import tj.nextshop.inventory.domain.exception.InsufficientStockException;
//import tj.nextshop.inventory.domain.model.Inventory;
//import tj.nextshop.inventory.domain.model.Reservation;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.test.context.SpringBootTest;
//import org.springframework.test.context.DynamicPropertyRegistry;
//import org.springframework.test.context.DynamicPropertySource;
//import org.testcontainers.containers.PostgreSQLContainer;
//import org.testcontainers.junit.jupiter.Container;
//import org.testcontainers.junit.jupiter.Testcontainers;
//
//import static org.assertj.core.api.Assertions.*;
//
//@SpringBootTest
//@Testcontainers
//class StockReservationTest {
//
//    @Container
//    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine")
//            .withDatabaseName("testdb")
//            .withUsername("test")
//            .withPassword("test");
//
//    @DynamicPropertySource
//    static void setProperties(DynamicPropertyRegistry registry) {
//        registry.add("spring.datasource.url", postgres::getJdbcUrl);
//        registry.add("spring.datasource.username", postgres::getUsername);
//        registry.add("spring.datasource.password", postgres::getPassword);
//        registry.add("eureka.client.enabled", () -> false);
//        registry.add("spring.kafka.bootstrap-servers", () -> "localhost:9092");
//        registry.add("outbox.publisher.enabled", () -> false);
//    }
//
//    @Autowired
//    private InventoryUseCase inventoryUseCase;
//
//    @Autowired
//    private StockReservationUseCase reservationUseCase;
//
//    private String testProductId;
//
//    @BeforeEach
//    void setUp() {
//        testProductId = "test-product-" + System.currentTimeMillis();
//        inventoryUseCase.createInventory(testProductId, "TEST-SKU", 100);
//    }
//
//    @Test
//    void shouldReserveStock() {
//        Reservation reservation = reservationUseCase.reserveStock("order-1", testProductId, 10);
//
//        assertThat(reservation).isNotNull();
//        assertThat(reservation.getReservationId()).isNotNull();
//        assertThat(reservation.getQuantity()).isEqualTo(10);
//
//        Inventory inventory = inventoryUseCase.getInventoryByProductId(testProductId);
//        assertThat(inventory.getReservedQuantity()).isEqualTo(10);
//        assertThat(inventory.getAvailableQuantity()).isEqualTo(90);
//    }
//
//    @Test
//    void shouldFailToReserveInsufficientStock() {
//        assertThatThrownBy(() ->
//                reservationUseCase.reserveStock("order-2", testProductId, 150))
//                .isInstanceOf(InsufficientStockException.class);
//    }
//
//    @Test
//    void shouldReleaseReservation() {
//        Reservation reservation = reservationUseCase.reserveStock("order-3", testProductId, 20);
//
//        reservationUseCase.releaseReservation(reservation.getReservationId());
//
//        Inventory inventory = inventoryUseCase.getInventoryByProductId(testProductId);
//        assertThat(inventory.getReservedQuantity()).isEqualTo(0);
//        assertThat(inventory.getAvailableQuantity()).isEqualTo(100);
//    }
//
//    @Test
//    void shouldConfirmReservation() {
//        Reservation reservation = reservationUseCase.reserveStock("order-4", testProductId, 30);
//
//        reservationUseCase.confirmReservation(reservation.getReservationId());
//
//        Inventory inventory = inventoryUseCase.getInventoryByProductId(testProductId);
//        assertThat(inventory.getQuantity()).isEqualTo(70);
//        assertThat(inventory.getReservedQuantity()).isEqualTo(0);
//        assertThat(inventory.getAvailableQuantity()).isEqualTo(70);
//    }
//}