//package tj.nextshop.user;
//
//
//import tj.nextshop.user.domain.model.User;
//import tj.nextshop.user.domain.model.Role;
//import tj.nextshop.user.domain.model.UserStatus;
//import tj.nextshop.user.application.port.out.UserRepository;
//import org.junit.jupiter.api.Test;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.test.context.SpringBootTest;
//import org.springframework.test.context.DynamicPropertyRegistry;
//import org.springframework.test.context.DynamicPropertySource;
//import org.testcontainers.containers.PostgreSQLContainer;
//import org.testcontainers.junit.jupiter.Container;
//import org.testcontainers.junit.jupiter.Testcontainers;
//
//import java.time.LocalDateTime;
//import java.util.Optional;
//
//import static org.assertj.core.api.Assertions.assertThat;
//
//@SpringBootTest
//@Testcontainers
//class UserServiceIntegrationTest {
//
//    @Container
//    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine")
//            .withDatabaseName("testdb")
//            .withUsername("test")
//            .withPassword("test");
//
//    @DynamicPropertySource
//    static void configureProperties(DynamicPropertyRegistry registry) {
//        registry.add("spring.datasource.url", postgres::getJdbcUrl);
//        registry.add("spring.datasource.username", postgres::getUsername);
//        registry.add("spring.datasource.password", postgres::getPassword);
//        registry.add("eureka.client.enabled", () -> false);
//        registry.add("spring.kafka.bootstrap-servers", () -> "localhost:9092");
//    }
//
//    @Autowired
//    private UserRepository userRepository;
//
//    @Test
//    void shouldSaveAndRetrieveUser() {
//        User user = User.builder()
//                .username("testuser")
//                .email("test@example.com")
//                .phoneNumber("123456789")
//                .phoneVerified(true)
//                .passwordHash("hashedpassword")
//                .firstName("Test")
//                .lastName("User")
//                .role(Role.CUSTOMER)
//                .status(UserStatus.ACTIVE)
//                .emailVerified(true)
//                .failedLoginAttempts(0)
//                .createdAt(LocalDateTime.now())
//                .updatedAt(LocalDateTime.now())
//                .build();
//
//        User savedUser = userRepository.save(user);
//
//        assertThat(savedUser.getId()).isNotNull();
//        assertThat(savedUser.getUsername()).isEqualTo("testuser");
//
//        Optional<User> retrievedUser = userRepository.findById(savedUser.getId());
//        assertThat(retrievedUser).isPresent();
//        assertThat(retrievedUser.get().getEmail()).isEqualTo("test@example.com");
//    }
//
//    @Test
//    void shouldFindUserByPhoneNumber() {
//        User user = User.builder()
//                .username("findbyusername")
//                .email("findbyusername@example.com")
//                .phoneNumber("223456789")
//                .phoneVerified(true)
//                .passwordHash("hashedpassword")
//                .firstName("Find")
//                .lastName("User")
//                .role(Role.CUSTOMER)
//                .status(UserStatus.ACTIVE)
//                .emailVerified(true)
//                .failedLoginAttempts(0)
//                .createdAt(LocalDateTime.now())
//                .updatedAt(LocalDateTime.now())
//                .build();
//
//        userRepository.save(user);
//
//        Optional<User> foundUser = userRepository.findByPhoneNumber("223456789");
//        assertThat(foundUser).isPresent();
//        assertThat(foundUser.get().getEmail()).isEqualTo("findbyusername@example.com");
//    }
//
//    @Test
//    void shouldCheckIfUserExists() {
//        User user = User.builder()
//                .username("existscheck")
//                .email("existscheck@example.com")
//                .phoneNumber("323456789")
//                .phoneVerified(true)
//                .passwordHash("hashedpassword")
//                .firstName("Exists")
//                .lastName("Check")
//                .role(Role.CUSTOMER)
//                .status(UserStatus.ACTIVE)
//                .emailVerified(true)
//                .failedLoginAttempts(0)
//                .createdAt(LocalDateTime.now())
//                .updatedAt(LocalDateTime.now())
//                .build();
//
//        userRepository.save(user);
//
//        boolean exists = userRepository.existsByEmail("existscheck@example.com");
//        assertThat(exists).isTrue();
//
//        boolean notExists = userRepository.existsByEmail("nonexistent@example.com");
//        assertThat(notExists).isFalse();
//    }
//}
