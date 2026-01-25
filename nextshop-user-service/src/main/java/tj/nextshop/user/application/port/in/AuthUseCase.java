package tj.nextshop.user.application.port.in;

import tj.nextshop.user.domain.model.User;

public interface AuthUseCase {

    record RegisterCommand(
            String username,
            String email,
            String password,
            String firstName,
            String lastName,
            String phoneNumber
    ) {}

    record LoginCommand(
            String usernameOrEmail,
            String password
    ) {}

    record TokenResponse(
            String accessToken,
            String refreshToken,
            Long expiresIn,
            String tokenType
    ) {}

    User register(RegisterCommand command);

    TokenResponse login(LoginCommand command);

    TokenResponse refreshToken(String refreshToken);

    void verifyEmail(String token);
}
