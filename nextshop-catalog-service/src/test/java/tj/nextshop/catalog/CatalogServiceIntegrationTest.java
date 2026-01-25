//package tj.nextshop.catalog;
//
//import tj.nextshop.catalog.adapter.in.rest.dto.ProductRequest;
//import io.restassured.RestAssured;
//import io.restassured.http.ContentType;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.springframework.boot.test.context.SpringBootTest;
//import org.springframework.boot.test.web.server.LocalServerPort;
//import org.springframework.test.context.DynamicPropertyRegistry;
//import org.springframework.test.context.DynamicPropertySource;
//import org.testcontainers.containers.KafkaContainer;
//import org.testcontainers.containers.MongoDBContainer;
//import org.testcontainers.junit.jupiter.Container;
//import org.testcontainers.junit.jupiter.Testcontainers;
//import org.testcontainers.utility.DockerImageName;
//
//import java.math.BigDecimal;
//import java.util.List;
//import java.util.Map;
//
//import static io.restassured.RestAssured.given;
//import static org.hamcrest.Matchers.*;
//
//@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
//@Testcontainers
//class CatalogServiceIntegrationTest {
//
//    @LocalServerPort
//    private Integer port;
//
//    @Container
//    static MongoDBContainer mongoDB = new MongoDBContainer("mongo:7.0");
//
//    @Container
//    static KafkaContainer kafka = new KafkaContainer(
//            DockerImageName.parse("confluentinc/cp-kafka:7.5.0"));
//
//    @DynamicPropertySource
//    static void configureProperties(DynamicPropertyRegistry registry) {
//        registry.add("spring.data.mongodb.uri", mongoDB::getReplicaSetUrl);
//        registry.add("spring.kafka.bootstrap-servers", kafka::getBootstrapServers);
//        registry.add("eureka.client.enabled", () -> false);
//    }
//
//    @BeforeEach
//    void setUp() {
//        RestAssured.baseURI = "http://localhost:" + port;
//    }
//
//    @Test
//    void shouldCreateAndRetrieveProduct() {
//        ProductRequest request = ProductRequest.builder()
//                .sku("TEST-SKU-001")
//                .name("Integration Test Product")
//                .description("Description for integration test")
//                .categoryId("cat-123")
//                .price(new BigDecimal("99.99"))
//                .currency("USD")
//                .stockQuantity(100)
//                .status("ACTIVE")
//                .tags(List.of("test", "integration"))
//                .attributes(Map.of("color", "blue"))
//                .build();
//
//        // Create
//        String productId = given()
//                .contentType(ContentType.JSON)
//                .body(request)
//                .when()
//                .post("/api/v1/products")
//                .then()
//                .statusCode(201)
//                .body("sku", equalTo("TEST-SKU-001"))
//                .body("name", equalTo("Integration Test Product"))
//                .extract().path("id");
//
//        // Retrieve
//        given()
//                .when()
//                .get("/api/v1/products/" + productId)
//                .then()
//                .statusCode(200)
//                .body("id", equalTo(productId))
//                .body("price.amount", equalTo(99.99f));
//    }
//
//    @Test
//    void shouldSearchProducts() {
//        // Create a product first
//        ProductRequest request = ProductRequest.builder()
//                .sku("SEARCH-SKU-001")
//                .name("Searchable Gaming Laptop")
//                .description("High performance gaming laptop")
//                .categoryId("electronics")
//                .price(new BigDecimal("1500.00"))
//                .currency("USD")
//                .stockQuantity(10)
//                .status("ACTIVE")
//                .build();
//
//        given()
//                .contentType(ContentType.JSON)
//                .body(request)
//                .when()
//                .post("/api/v1/products")
//                .then()
//                .statusCode(201);
//
//        // Search
//        given()
//                .param("q", "Gaming")
//                .param("page", 0)
//                .param("size", 10)
//                .when()
//                .get("/api/v1/search")
//                .then()
//                .statusCode(200)
//                .body("content", hasSize(greaterThanOrEqualTo(1)))
//                .body("content[0].name", containsString("Gaming"));
//    }
//}