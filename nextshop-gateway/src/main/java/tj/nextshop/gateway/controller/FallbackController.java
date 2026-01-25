package tj.nextshop.gateway.controller;


import tj.nextshop.common.constants.ErrorCodes;
import tj.nextshop.common.dto.ErrorResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

@Slf4j
@RestController
@RequestMapping("/fallback")
public class FallbackController {

    @GetMapping("/{serviceName}")
    public ResponseEntity<ErrorResponse> fallback(@PathVariable String serviceName) {
        log.warn("Fallback triggered for service: {}", serviceName);

        ErrorResponse errorResponse = ErrorResponse.builder()
                .errorCode(ErrorCodes.SERVICE_UNAVAILABLE)
                .message(String.format("%s is currently unavailable. Please try again later.", serviceName))
                .timestamp(LocalDateTime.now())
                .build();

        return ResponseEntity
                .status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(errorResponse);
    }

    @GetMapping("/user-service")
    public ResponseEntity<ErrorResponse> userServiceFallback() {
        return fallback("User Service");
    }

    @GetMapping("/auth-service")
    public ResponseEntity<ErrorResponse> authServiceFallback() {
        return fallback("Authentication Service");
    }

    @GetMapping("/product-service")
    public ResponseEntity<ErrorResponse> productServiceFallback() {
        return fallback("Product Service");
    }

    @GetMapping("/order-service")
    public ResponseEntity<ErrorResponse> orderServiceFallback() {
        return fallback("Order Service");
    }

    @GetMapping("/payment-service")
    public ResponseEntity<ErrorResponse> paymentServiceFallback() {
        return fallback("Payment Service");
    }

    @GetMapping("/inventory-service")
    public ResponseEntity<ErrorResponse> inventoryServiceFallback() {
        return fallback("Inventory Service");
    }

    @GetMapping("/notification-service")
    public ResponseEntity<ErrorResponse> notificationServiceFallback() {
        return fallback("Notification Service");
    }

    @GetMapping("/recommendation-service")
    public ResponseEntity<ErrorResponse> recommendationServiceFallback() {
        return fallback("Recommendation Service");
    }
}
