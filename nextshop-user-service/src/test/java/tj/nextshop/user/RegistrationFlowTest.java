//package tj.nextshop.user;
//
//
//import tj.nextshop.user.adapter.in.rest.dto.RegisterRequest;
//import tj.nextshop.user.adapter.in.rest.dto.UserResponse;
//import io.restassured.RestAssured;
//import io.restassured.http.ContentType;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.springframework.boot.test.context.SpringBootTest;
//import org.springframework.boot.test.web.server.LocalServerPort;
//import org.springframework.test.context.DynamicPropertyRegistry;
//import org.springframework.test.context.DynamicPropertySource;
//import org.testcontainers.containers.KafkaContainer;
//import org.testcontainers.containers.PostgreSQLContainer;
//import org.testcontainers.junit.jupiter.Container;
//import org.testcontainers.junit.jupiter.Testcontainers;
//import org.testcontainers.utility.DockerImageName;
//
//import static io.restassured.RestAssured.given;
//import static org.hamcrest.Matchers.*;
//
//@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
//@Testcontainers
//class RegistrationFlowTest {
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
//    @Container
//    static KafkaContainer kafka = new KafkaContainer(
//            DockerImageName.parse("confluentinc/cp-kafka:7.5.0"));
//
//    @DynamicPropertySource
//    static void configureProperties(DynamicPropertyRegistry registry) {
//        registry.add("spring.datasource.url", postgres::getJdbcUrl);
//        registry.add("spring.datasource.username", postgres::getUsername);
//        registry.add("spring.datasource.password", postgres::getPassword);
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
//    void shouldRegisterNewUser() {
//        RegisterRequest request = new RegisterRequest(
//                "testuser",
//                "test@example.com",
//                "Password123",
//                "Test",
//                "User",
//                "+1234567890"
//        );
//
//        given()
//                .contentType(ContentType.JSON)
//                .body(request)
//                .when()
//                .post("/auth/register")
//                .then()
//                .statusCode(201)
//                .body("id", notNullValue())
//                .body("username", equalTo("testuser"))
//                .body("email", equalTo("test@example.com"))
//                .body("firstName", equalTo("Test"))
//                .body("lastName", equalTo("User"))
//                .body("role", equalTo("CUSTOMER"))
//                .body("status", equalTo("PENDING_VERIFICATION"))
//                .body("emailVerified", equalTo(false));
//    }
//
//    @Test
//    void shouldNotRegisterDuplicateUsername() {
//        RegisterRequest request = new RegisterRequest(
//                "testuser2",
//                "test2@example.com",
//                "Password123",
//                "Test",
//                "User",
//                "+1234567890"
//        );
//
//        // First registration
//        given()
//                .contentType(ContentType.JSON)
//                .body(request)
//                .when()
//                .post("/auth/register")
//                .then()
//                .statusCode(201);
//
//        // Duplicate registration
//        given()
//                .contentType(ContentType.JSON)
//                .body(request)
//                .when()
//                .post("/auth/register")
//                .then()
//                .statusCode(409)
//                .body("message", containsString("already exists"));
//    }
//
//    @Test
//    void shouldValidateRegistrationFields() {
//        RegisterRequest request = new RegisterRequest(
//                "ab",  // Too short
//                "invalid-email",
//                "weak",  // Too short and weak
//                "",
//                "",
//                "invalid"
//        );
//
//        given()
//                .contentType(ContentType.JSON)
//                .body(request)
//                .when()
//                .post("/auth/register")
//                .then()
//                .statusCode(422)
//                .body("validationErrors", hasSize(greaterThan(0)));
//    }
//}
