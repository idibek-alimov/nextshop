package tj.nextshop.user.application.service;


import tj.nextshop.common.exception.ResourceNotFoundException;
import tj.nextshop.user.application.port.in.PasswordResetUseCase;
import tj.nextshop.user.application.port.out.CacheRepository;
import tj.nextshop.user.application.port.out.UserRepository;
import tj.nextshop.user.domain.exception.InvalidTokenException;
import tj.nextshop.user.domain.model.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class PasswordResetService implements PasswordResetUseCase {

    private final UserRepository userRepository;
    private final CacheRepository cacheRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${password-reset.token-expiration}")
    private Long tokenExpiration;

    @Override
    public void requestPasswordReset(RequestPasswordResetCommand command) {
        log.info("Password reset requested for email: {}", command.email());

        User user = userRepository.findByEmail(command.email())
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", command.email()));

        // Generate reset token
        String resetToken = UUID.randomUUID().toString();
        String tokenKey = "password_reset:" + resetToken;

        cacheRepository.save(tokenKey, user.getId().toString(), Duration.ofSeconds(tokenExpiration));

        // In production, send email with reset link
        // For now, just log the token
        log.info("Password reset token generated: {} for user: {}", resetToken, user.getUsername());
    }

    @Override
    @Transactional
    public void resetPassword(ResetPasswordCommand command) {
        log.info("Resetting password with token");

        String tokenKey = "password_reset:" + command.token();
        String userIdStr = cacheRepository.get(tokenKey)
                .orElseThrow(() -> new InvalidTokenException("Invalid or expired reset token"));

        Long userId = Long.parseLong(userIdStr);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        // Update password
        user.setPasswordHash(passwordEncoder.encode(command.newPassword()));
        user.setUpdatedAt(LocalDateTime.now());
        userRepository.save(user);

        // Delete token
        cacheRepository.delete(tokenKey);

        log.info("Password reset successfully for user: {}", user.getUsername());
    }

    @Override
    public void validateResetToken(String token) {
        String tokenKey = "password_reset:" + token;
        if (!cacheRepository.exists(tokenKey)) {
            throw new InvalidTokenException("Invalid or expired reset token");
        }
    }
}
