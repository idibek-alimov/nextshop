package tj.nextshop.user.adapter.in.rest;


import tj.nextshop.user.adapter.in.rest.dto.PasswordResetRequest;
import tj.nextshop.user.adapter.in.rest.dto.ResetPasswordRequest;
import tj.nextshop.user.application.port.in.PasswordResetUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/password")
@RequiredArgsConstructor
@Tag(name = "Password Reset", description = "Password reset endpoints")
public class PasswordResetController {

    private final PasswordResetUseCase passwordResetUseCase;

    @PostMapping("/reset-request")
    @Operation(summary = "Request password reset")
    public ResponseEntity<String> requestPasswordReset(@Valid @RequestBody PasswordResetRequest request) {
        PasswordResetUseCase.RequestPasswordResetCommand command =
                new PasswordResetUseCase.RequestPasswordResetCommand(request.getEmail());

        passwordResetUseCase.requestPasswordReset(command);
        return ResponseEntity.ok("Password reset email sent");
    }

    @PostMapping("/reset")
    @Operation(summary = "Reset password with token")
    public ResponseEntity<String> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        PasswordResetUseCase.ResetPasswordCommand command =
                new PasswordResetUseCase.ResetPasswordCommand(
                        request.getToken(),
                        request.getNewPassword()
                );

        passwordResetUseCase.resetPassword(command);
        return ResponseEntity.ok("Password reset successfully");
    }

    @GetMapping("/validate-token")
    @Operation(summary = "Validate reset token")
    public ResponseEntity<String> validateToken(@RequestParam String token) {
        passwordResetUseCase.validateResetToken(token);
        return ResponseEntity.ok("Token is valid");
    }
}