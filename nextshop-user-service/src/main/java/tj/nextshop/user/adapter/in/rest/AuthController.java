package tj.nextshop.user.adapter.in.rest;

import tj.nextshop.user.adapter.in.rest.dto.*;
import tj.nextshop.user.application.port.in.AuthUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "User authentication endpoints")
public class AuthController {

    private final AuthUseCase authUseCase;

    @PostMapping("/otp/send")
    @Operation(summary = "Send OTP to phone number")
    public ResponseEntity<Void> sendOtp(@Valid @RequestBody SendOtpRequest request) {
        AuthUseCase.SendOtpCommand command = new AuthUseCase.SendOtpCommand(
                request.getPhoneNumber());

        authUseCase.sendOtp(command);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/otp/verify")
    @Operation(summary = "Verify OTP and login/register")
    public ResponseEntity<AuthUseCase.TokenResponse> verifyOtp(@Valid @RequestBody VerifyOtpRequest request) {
        AuthUseCase.VerifyOtpCommand command = new AuthUseCase.VerifyOtpCommand(
                request.getPhoneNumber(),
                request.getCode());

        AuthUseCase.TokenResponse response = authUseCase.verifyOtp(command);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/refresh")
    @Operation(summary = "Refresh access token")
    public ResponseEntity<AuthUseCase.TokenResponse> refreshToken(@RequestParam String refreshToken) {
        AuthUseCase.TokenResponse response = authUseCase.refreshToken(refreshToken);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/verify-email")
    @Operation(summary = "Verify email address")
    public ResponseEntity<String> verifyEmail(@RequestParam String token) {
        authUseCase.verifyEmail(token);
        return ResponseEntity.ok("Email verified successfully");
    }
}
