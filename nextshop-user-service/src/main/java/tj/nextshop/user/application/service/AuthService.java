package tj.nextshop.user.application.service;


import tj.nextshop.common.exception.ResourceNotFoundException;
import tj.nextshop.user.application.port.in.AuthUseCase;
import tj.nextshop.user.application.port.out.CacheRepository;
import tj.nextshop.user.application.port.out.EventPublisher;
import tj.nextshop.user.application.port.out.UserRepository;
import tj.nextshop.user.config.JwtConfig;
import tj.nextshop.user.domain.event.UserRegisteredEvent;
import tj.nextshop.user.domain.exception.InvalidCredentialsException;
import tj.nextshop.user.domain.exception.InvalidTokenException;
import tj.nextshop.user.domain.exception.UserAlreadyExistsException;
import tj.nextshop.user.domain.model.Role;
import tj.nextshop.user.domain.model.User;
import tj.nextshop.user.domain.model.UserStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService implements AuthUseCase {

    private final UserRepository userRepository;
    private final CacheRepository cacheRepository;
    private final EventPublisher eventPublisher;
    private final PasswordEncoder passwordEncoder;
    private final JwtConfig jwtConfig;

    @Override
    @Transactional
    public User register(RegisterCommand command) {
        log.info("Registering new user: {}", command.username());

        // Validate uniqueness
        if (userRepository.existsByUsername(command.username())) {
            throw new UserAlreadyExistsException("username", command.username());
        }

        if (userRepository.existsByEmail(command.email())) {
            throw new UserAlreadyExistsException("email", command.email());
        }

        // Create user
        User user = User.builder()
                .username(command.username())
                .email(command.email())
                .passwordHash(passwordEncoder.encode(command.password()))
                .firstName(command.firstName())
                .lastName(command.lastName())
                .phoneNumber(command.phoneNumber())
                .role(Role.CUSTOMER)
                .status(UserStatus.PENDING_VERIFICATION)
                .emailVerified(false)
                .failedLoginAttempts(0)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        user = userRepository.save(user);

        // Generate email verification token
        String verificationToken = UUID.randomUUID().toString();
        String tokenKey = "email_verification:" + verificationToken;
        cacheRepository.save(tokenKey, user.getId().toString(), Duration.ofDays(1));

        // Publish event
        UserRegisteredEvent event = UserRegisteredEvent.builder()
                .userId(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .role(user.getRole().name())
                .registeredAt(user.getCreatedAt())
                .build();

        eventPublisher.publishUserRegistered(event);

        log.info("User registered successfully: {}", user.getUsername());
        return user;
    }

    @Override
    @Transactional
    public TokenResponse login(LoginCommand command) {
        log.info("Login attempt for: {}", command.usernameOrEmail());

        // Find user by username or email
        User user = userRepository.findByUsername(command.usernameOrEmail())
                .or(() -> userRepository.findByEmail(command.usernameOrEmail()))
                .orElseThrow(InvalidCredentialsException::new);

        // Check if account is locked
        if (user.isAccountLocked()) {
            throw new InvalidCredentialsException();
        }

        // Verify password
        if (!passwordEncoder.matches(command.password(), user.getPasswordHash())) {
            handleFailedLogin(user);
            throw new InvalidCredentialsException();
        }

        // Check if account is active
        if (!user.isActive()) {
            throw new InvalidCredentialsException();
        }

        // Reset failed login attempts
        user.setFailedLoginAttempts(0);
        user.setLastLoginAt(LocalDateTime.now());
        userRepository.save(user);

        // Generate tokens
        String accessToken = jwtConfig.generateToken(user);
        String refreshToken = jwtConfig.generateRefreshToken(user);

        log.info("Login successful for user: {}", user.getUsername());

        return new TokenResponse(
                accessToken,
                refreshToken,
                jwtConfig.getExpiration(),
                "Bearer"
        );
    }

    @Override
    public TokenResponse refreshToken(String refreshToken) {
        log.info("Refreshing token");

        if (!jwtConfig.validateToken(refreshToken)) {
            throw new InvalidTokenException("Invalid refresh token");
        }

        String username = jwtConfig.extractUsername(refreshToken);
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User", "username", username));

        String newAccessToken = jwtConfig.generateToken(user);
        String newRefreshToken = jwtConfig.generateRefreshToken(user);

        return new TokenResponse(
                newAccessToken,
                newRefreshToken,
                jwtConfig.getExpiration(),
                "Bearer"
        );
    }

    @Override
    @Transactional
    public void verifyEmail(String token) {
        log.info("Verifying email with token");

        String tokenKey = "email_verification:" + token;
        String userIdStr = cacheRepository.get(tokenKey)
                .orElseThrow(() -> new InvalidTokenException("Invalid or expired verification token"));

        Long userId = Long.parseLong(userIdStr);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        user.setEmailVerified(true);
        user.setStatus(UserStatus.ACTIVE);
        userRepository.save(user);

        // Delete token
        cacheRepository.delete(tokenKey);

        log.info("Email verified successfully for user: {}", user.getUsername());
    }

    private void handleFailedLogin(User user) {
        int attempts = user.getFailedLoginAttempts() + 1;
        user.setFailedLoginAttempts(attempts);

        // Lock account after 5 failed attempts
        if (attempts >= 5) {
            user.setAccountLockedUntil(LocalDateTime.now().plusMinutes(30));
            log.warn("Account locked for user: {}", user.getUsername());
        }

        userRepository.save(user);
    }
}
