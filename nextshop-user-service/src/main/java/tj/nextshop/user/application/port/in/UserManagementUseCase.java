package tj.nextshop.user.application.port.in;

import tj.nextshop.user.domain.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface UserManagementUseCase {

    record UpdateProfileCommand(
            Long userId,
            String firstName,
            String lastName,
            String phoneNumber
    ) {}

    record ChangePasswordCommand(
            Long userId,
            String currentPassword,
            String newPassword
    ) {}

    User getUserById(Long userId);

    User getUserByUsername(String username);

    User getUserByEmail(String email);

    Page<User> getAllUsers(Pageable pageable);

    User updateProfile(UpdateProfileCommand command);

    void changePassword(ChangePasswordCommand command);

    void deleteUser(Long userId);
}
