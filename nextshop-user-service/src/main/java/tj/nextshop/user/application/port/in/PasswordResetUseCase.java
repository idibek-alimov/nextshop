package tj.nextshop.user.application.port.in;

public interface PasswordResetUseCase {

    record RequestPasswordResetCommand(
            String email
    ) {}

    record ResetPasswordCommand(
            String token,
            String newPassword
    ) {}

    void requestPasswordReset(RequestPasswordResetCommand command);

    void resetPassword(ResetPasswordCommand command);

    void validateResetToken(String token);
}