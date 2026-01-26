//package tj.nextshop.inventory;
//
//
//import tj.nextshop.inventory.adapter.in.rest.dto.ReserveStockRequest;
//import tj.nextshop.inventory.adapter.in.rest.dto.StockCheckRequest;
//import io.restassured.RestAssured;
//import io.restassured.http.ContentType;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.springframework.boot.test.context.SpringBootTest;
//import org.springframework.boot.test.web.server.LocalServerPort;
//import org.springframework.test.context.DynamicPropertyRegistry;
//import org.springframework.test.context.DynamicPropertySource;
//import org.testcontainers.containers.PostgreSQLContainer;
//import org.testcontainers.junit.jupiter.Container;
//import org.testcontainers.junit.jupiter.Testcontainers;
//
//import java.util.Arrays;
//
//import static io.restassured.RestAssured.given;
//import static org.hamcrest.Matchers.*;
//
//@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
//@Testcontainers
//class InventoryServiceIntegrationTest {
//
//    @LocalServerPort
//    private Integer port;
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
//    @BeforeEach
//    void setUp() {
//        RestAssured.baseURI = "http://localhost:" + port;
//    }
//
//    @Test
//    void shouldCheckAvailability() {
//        StockCheckRequest request = new StockCheckRequest(
//                Arrays.asList("product-1", "product-2")
//        );
//
//        given()
//                .contentType(ContentType.JSON)
//                .body(request)
//                .when()
//                .post("/api/v1/inventory/check-availability")
//                .then()
//                .statusCode(200)
//                .body("stocks", notNullValue());
//    }
//
//    @Test
//    void shouldReserveStock() {
//        ReserveStockRequest request = new ReserveStockRequest(
//                "order-123",
//                "product-test",
//                5
//        );
//
//        given()
//                .contentType(ContentType.JSON)
//                .body(request)
//                .when()
//                .post("/api/v1/inventory/reserve")
//                .then()
//                .statusCode(anyOf(is(201), is(401))); // 401 if no auth, 201 if successful
//    }
//}
