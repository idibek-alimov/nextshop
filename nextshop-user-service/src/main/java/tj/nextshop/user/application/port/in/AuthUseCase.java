package tj.nextshop.user.application.port.in;

import tj.nextshop.user.domain.model.User;

public interface AuthUseCase {

        record SendOtpCommand(
                        String phoneNumber) {
        }

        record VerifyOtpCommand(
                        String phoneNumber,
                        String code) {
        }

        record TokenResponse(
                        String accessToken,
                        String refreshToken,
                        Long expiresIn,
                        String tokenType) {
        }

        void sendOtp(SendOtpCommand command);

        TokenResponse verifyOtp(VerifyOtpCommand command);

        TokenResponse refreshToken(String refreshToken);

        void verifyEmail(String token);
}
