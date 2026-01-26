//package tj.nextshop.cart;
//
//
//import tj.nextshop.cart.adapter.in.rest.dto.AddItemRequest;
//import io.restassured.RestAssured;
//import io.restassured.http.ContentType;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.springframework.boot.test.context.SpringBootTest;
//import org.springframework.boot.test.web.server.LocalServerPort;
//import org.springframework.test.context.DynamicPropertyRegistry;
//import org.springframework.test.context.DynamicPropertySource;
//import org.testcontainers.containers.GenericContainer;
//import org.testcontainers.junit.jupiter.Container;
//import org.testcontainers.junit.jupiter.Testcontainers;
//import org.testcontainers.utility.DockerImageName;
//
//import java.math.BigDecimal;
//
//import static io.restassured.RestAssured.given;
//import static org.hamcrest.Matchers.*;
//
//@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
//@Testcontainers
//class CartServiceIntegrationTest {
//
//    @LocalServerPort
//    private Integer port;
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
//        registry.add("spring.kafka.bootstrap-servers", () -> "localhost:9092");
//    }
//
//    @BeforeEach
//    void setUp() {
//        RestAssured.baseURI = "http://localhost:" + port;
//    }
//
//    @Test
//    void shouldGetEmptyCart() {
//        given()
//                .header("X-User-Id", "test-user")
//                .when()
//                .get("/api/v1/cart")
//                .then()
//                .statusCode(200)
//                .body("userId", equalTo("test-user"))
//                .body("totalItems", equalTo(0))
//                .body("items", hasSize(0));
//    }
//
//    @Test
//    void shouldAddItemToCart() {
//        AddItemRequest request = new AddItemRequest(
//                "product-1",
//                "Test Product",
//                "SKU-001",
//                new BigDecimal("99.99"),
//                2,
//                "http://image.url"
//        );
//
//        given()
//                .header("X-User-Id", "test-user-2")
//                .contentType(ContentType.JSON)
//                .body(request)
//                .when()
//                .post("/api/v1/cart/items")
//                .then()
//                .statusCode(201)
//                .body("totalItems", equalTo(2))
//                .body("items", hasSize(1))
//                .body("items[0].productId", equalTo("product-1"))
//                .body("items[0].quantity", equalTo(2));
//    }
//}
