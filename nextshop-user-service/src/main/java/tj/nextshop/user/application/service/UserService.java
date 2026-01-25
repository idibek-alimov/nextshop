package tj.nextshop.user.application.service;


import tj.nextshop.common.exception.InvalidRequestException;
import tj.nextshop.common.exception.ResourceNotFoundException;
import tj.nextshop.user.application.port.in.UserManagementUseCase;
import tj.nextshop.user.application.port.out.EventPublisher;
import tj.nextshop.user.application.port.out.UserRepository;
import tj.nextshop.user.domain.event.UserUpdatedEvent;
import tj.nextshop.user.domain.model.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService implements UserManagementUseCase {

    private final UserRepository userRepository;
    private final EventPublisher eventPublisher;
    private final PasswordEncoder passwordEncoder;

    @Override
    public User getUserById(Long userId) {
        log.debug("Getting user by ID: {}", userId);
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
    }

    @Override
    public User getUserByUsername(String username) {
        log.debug("Getting user by username: {}", username);
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User", "username", username));
    }

    @Override
    public User getUserByEmail(String email) {
        log.debug("Getting user by email: {}", email);
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", email));
    }

    @Override
    public Page<User> getAllUsers(Pageable pageable) {
        log.debug("Getting all users, page: {}", pageable.getPageNumber());
        return userRepository.findAll(pageable);
    }

    @Override
    @Transactional
    public User updateProfile(UpdateProfileCommand command) {
        log.info("Updating profile for user: {}", command.userId());

        User user = getUserById(command.userId());

        user.setFirstName(command.firstName());
        user.setLastName(command.lastName());
        user.setPhoneNumber(command.phoneNumber());
        user.setUpdatedAt(LocalDateTime.now());

        user = userRepository.save(user);

        // Publish event
        UserUpdatedEvent event = UserUpdatedEvent.builder()
                .userId(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .updatedAt(user.getUpdatedAt())
                .build();

        eventPublisher.publishUserUpdated(event);

        log.info("Profile updated successfully for user: {}", user.getUsername());
        return user;
    }

    @Override
    @Transactional
    public void changePassword(ChangePasswordCommand command) {
        log.info("Changing password for user: {}", command.userId());

        User user = getUserById(command.userId());

        // Verify current password
        if (!passwordEncoder.matches(command.currentPassword(), user.getPasswordHash())) {
            throw new InvalidRequestException("Current password is incorrect");
        }

        // Update password
        user.setPasswordHash(passwordEncoder.encode(command.newPassword()));
        user.setUpdatedAt(LocalDateTime.now());

        userRepository.save(user);

        log.info("Password changed successfully for user: {}", user.getUsername());
    }

    @Override
    @Transactional
    public void deleteUser(Long userId) {
        log.info("Deleting user: {}", userId);

        User user = getUserById(userId);
        userRepository.deleteById(userId);

        log.info("User deleted successfully: {}", user.getUsername());
    }
}
