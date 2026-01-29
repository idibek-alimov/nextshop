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
import tj.nextshop.user.domain.model.Role;
import tj.nextshop.user.domain.model.User;
import tj.nextshop.user.domain.model.UserStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService implements AuthUseCase {

    private final UserRepository userRepository;
    private final CacheRepository cacheRepository;
    private final EventPublisher eventPublisher;
    private final JwtConfig jwtConfig;

    @Override
    @Transactional
    public void sendOtp(SendOtpCommand command) {
        log.info("Sending OTP to: {}", command.phoneNumber());

        // Generate 6-digit OTP
        String otp = String.valueOf((int) (Math.random() * 900000) + 100000);

        // Store in Redis with 5 minutes expiration
        String key = "otp:" + command.phoneNumber();
        cacheRepository.save(key, otp, Duration.ofMinutes(5));

        // In a real application, we would send SMS here
        // For now, we just log it
        log.info("Generated OTP for {}: {}", command.phoneNumber(), otp);
    }

    @Override
    @Transactional
    public TokenResponse verifyOtp(VerifyOtpCommand command) {
        log.info("Verifying OTP for: {}", command.phoneNumber());

        String key = "otp:" + command.phoneNumber();
        String storedOtp = cacheRepository.get(key)
                .orElseThrow(() -> new InvalidTokenException("Invalid or expired OTP"));

        if (!storedOtp.equals(command.code())) {
            throw new InvalidTokenException("Invalid OTP");
        }

        // OTP verified, clear it
        cacheRepository.delete(key);

        // Find or create user
        User user = userRepository.findByPhoneNumber(command.phoneNumber())
                .orElseGet(() -> createNewUser(command.phoneNumber()));

        // Check if account is locked/inactive (but for new users it's ACTIVE)
        if (user.isAccountLocked()) {
            throw new InvalidCredentialsException();
        }

        // If user was pending, activate them
        if (user.getStatus() == UserStatus.PENDING_VERIFICATION) {
            user.setStatus(UserStatus.ACTIVE);
            user.setPhoneVerified(true); // Should be true since they just verified OTP
            userRepository.save(user);
        }

        // Reset failed login attempts
        user.setFailedLoginAttempts(0);
        user.setLastLoginAt(LocalDateTime.now());
        userRepository.save(user);

        // Generate tokens
        return generateTokens(user);
    }

    private User createNewUser(String phoneNumber) {
        log.info("Creating new user for phone: {}", phoneNumber);

        User user = User.builder()
                .phoneNumber(phoneNumber)
                .role(Role.CUSTOMER)
                .status(UserStatus.ACTIVE)
                .phoneVerified(true)
                .emailVerified(false)
                .failedLoginAttempts(0)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        User savedUser = userRepository.save(user);

        // Publish event
        UserRegisteredEvent event = UserRegisteredEvent.builder()
                .userId(savedUser.getId())
                .username(null) // Username is null initially
                .email(null) // Email is null initially
                .role(savedUser.getRole().name())
                .registeredAt(savedUser.getCreatedAt())
                .build();

        eventPublisher.publishUserRegistered(event);

        return savedUser;
    }

    private TokenResponse generateTokens(User user) {
        String accessToken = jwtConfig.generateToken(user);
        String refreshToken = jwtConfig.generateRefreshToken(user);

        log.info("Login successful for user: {}", user.getId());

        return new TokenResponse(
                accessToken,
                refreshToken,
                jwtConfig.getExpiration(),
                "Bearer");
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
                "Bearer");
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

}
