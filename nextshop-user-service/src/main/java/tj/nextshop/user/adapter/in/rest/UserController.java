package tj.nextshop.user.adapter.in.rest;


import tj.nextshop.common.dto.PageResponse;
import tj.nextshop.user.adapter.in.rest.dto.ChangePasswordRequest;
import tj.nextshop.user.adapter.in.rest.dto.UpdateProfileRequest;
import tj.nextshop.user.adapter.in.rest.dto.UserResponse;
import tj.nextshop.user.application.port.in.UserManagementUseCase;
import tj.nextshop.user.domain.model.User;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
@SecurityRequirement(name = "Bearer Authentication")
@Tag(name = "User Management", description = "User profile and management endpoints")
public class UserController {

    private final UserManagementUseCase userManagementUseCase;

    @GetMapping("/me")
    @Operation(summary = "Get current user profile")
    public ResponseEntity<UserResponse> getCurrentUser(@RequestHeader("X-User-Id") Long userId) {
        User user = userManagementUseCase.getUserById(userId);
        return ResponseEntity.ok(toResponse(user));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or #userId == #id")
    @Operation(summary = "Get user by ID")
    public ResponseEntity<UserResponse> getUserById(
            @PathVariable Long id,
            @RequestHeader("X-User-Id") Long userId) {
        User user = userManagementUseCase.getUserById(id);
        return ResponseEntity.ok(toResponse(user));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get all users (Admin only)")
    public ResponseEntity<PageResponse<UserResponse>> getAllUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        Pageable pageable = PageRequest.of(page, size);
        Page<User> users = userManagementUseCase.getAllUsers(pageable);

        List<UserResponse> content = users.getContent().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());

        PageResponse<UserResponse> response = PageResponse.<UserResponse>builder()
                .content(content)
                .pageNumber(users.getNumber())
                .pageSize(users.getSize())
                .totalElements(users.getTotalElements())
                .totalPages(users.getTotalPages())
                .last(users.isLast())
                .first(users.isFirst())
                .build();

        return ResponseEntity.ok(response);
    }

    @PutMapping("/me")
    @Operation(summary = "Update current user profile")
    public ResponseEntity<UserResponse> updateProfile(
            @RequestHeader("X-User-Id") Long userId,
            @Valid @RequestBody UpdateProfileRequest request) {

        UserManagementUseCase.UpdateProfileCommand command =
                new UserManagementUseCase.UpdateProfileCommand(
                        userId,
                        request.getFirstName(),
                        request.getLastName(),
                        request.getPhoneNumber()
                );

        User user = userManagementUseCase.updateProfile(command);
        return ResponseEntity.ok(toResponse(user));
    }

    @PutMapping("/me/password")
    @Operation(summary = "Change password")
    public ResponseEntity<String> changePassword(
            @RequestHeader("X-User-Id") Long userId,
            @Valid @RequestBody ChangePasswordRequest request) {

        UserManagementUseCase.ChangePasswordCommand command =
                new UserManagementUseCase.ChangePasswordCommand(
                        userId,
                        request.getCurrentPassword(),
                        request.getNewPassword()
                );

        userManagementUseCase.changePassword(command);
        return ResponseEntity.ok("Password changed successfully");
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete user (Admin only)")
    public ResponseEntity<String> deleteUser(@PathVariable Long id) {
        userManagementUseCase.deleteUser(id);
        return ResponseEntity.ok("User deleted successfully");
    }

    private UserResponse toResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                user.getPhoneNumber(),
                user.getRole().name(),
                user.getStatus().name(),
                user.getEmailVerified()
        );
    }
}
