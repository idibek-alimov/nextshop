//package tj.nextshop.user;
//
//
//import tj.nextshop.user.adapter.in.rest.dto.LoginRequest;
//import tj.nextshop.user.adapter.in.rest.dto.RegisterRequest;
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
//class AuthenticationFlowTest {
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
//    void shouldLoginWithValidCredentials() {
//        // Register first
//        RegisterRequest registerRequest = new RegisterRequest(
//                "logintest",
//                "logintest@example.com",
//                "Password123",
//                "Login",
//                "Test",
//                null
//        );
//
//        given()
//                .contentType(ContentType.JSON)
//                .body(registerRequest)
//                .when()
//                .post("/auth/register");
//
//        // Manually activate user (in real scenario, would be done via email verification)
//        // For testing, we'll use the admin account
//
//        LoginRequest loginRequest = new LoginRequest("admin", "admin123");
//
//        given()
//                .contentType(ContentType.JSON)
//                .body(loginRequest)
//                .when()
//                .post("/auth/login")
//                .then()
//                .statusCode(200)
//                .body("accessToken", notNullValue())
//                .body("refreshToken", notNullValue())
//                .body("tokenType", equalTo("Bearer"))
//                .body("expiresIn", greaterThan(0));
//    }
//
//    @Test
//    void shouldNotLoginWithInvalidCredentials() {
//        LoginRequest loginRequest = new LoginRequest("nonexistent", "wrongpassword");
//
//        given()
//                .contentType(ContentType.JSON)
//                .body(loginRequest)
//                .when()
//                .post("/auth/login")
//                .then()
//                .statusCode(400)
//                .body("message", containsString("Invalid"));
//    }
//
//    @Test
//    void shouldRefreshToken() {
//        // Login first
//        LoginRequest loginRequest = new LoginRequest("admin", "admin123");
//
//        String refreshToken = given()
//                .contentType(ContentType.JSON)
//                .body(loginRequest)
//                .when()
//                .post("/auth/login")
//                .then()
//                .statusCode(200)
//                .extract()
//                .path("refreshToken");
//
//        // Refresh token
//        given()
//                .queryParam("refreshToken", refreshToken)
//                .when()
//                .post("/auth/refresh")
//                .then()
//                .statusCode(200)
//                .body("accessToken", notNullValue())
//                .body("refreshToken", notNullValue());
//    }
//}