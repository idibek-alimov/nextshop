package tj.nextshop.cart.adapter.in.rest;


import tj.nextshop.cart.adapter.in.rest.dto.*;
import tj.nextshop.cart.application.port.in.CartUseCase;
import tj.nextshop.cart.domain.model.Cart;
import tj.nextshop.cart.domain.model.CartItem;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/cart")
@RequiredArgsConstructor
@SecurityRequirement(name = "Bearer Authentication")
@Tag(name = "Shopping Cart", description = "High-performance Redis-backed shopping cart operations")
public class CartController {

    private final CartUseCase cartUseCase;

    @GetMapping
    @Operation(summary = "Get user's shopping cart")
    public ResponseEntity<CartResponse> getCart(@RequestHeader("X-User-Id") String userId) {
        Cart cart = cartUseCase.getCart(userId);
        return ResponseEntity.ok(toResponse(cart, userId));
    }

    @PostMapping("/items")
    @Operation(summary = "Add item to cart")
    public ResponseEntity<CartResponse> addItem(
            @RequestHeader("X-User-Id") String userId,
            @Valid @RequestBody AddItemRequest request) {

        CartItem item = CartItem.builder()
                .productId(request.getProductId())
                .productName(request.getProductName())
                .productSku(request.getProductSku())
                .price(request.getPrice())
                .quantity(request.getQuantity())
                .imageUrl(request.getImageUrl())
                .addedAt(LocalDateTime.now())
                .build();

        Cart cart = cartUseCase.addItem(userId, item);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(cart, userId));
    }

    @PutMapping("/items/{productId}")
    @Operation(summary = "Update item quantity")
    public ResponseEntity<CartResponse> updateItemQuantity(
            @RequestHeader("X-User-Id") String userId,
            @PathVariable String productId,
            @Valid @RequestBody UpdateItemRequest request) {

        Cart cart = cartUseCase.updateItemQuantity(userId, productId, request.getQuantity());
        return ResponseEntity.ok(toResponse(cart, userId));
    }

    @DeleteMapping("/items/{productId}")
    @Operation(summary = "Remove item from cart")
    public ResponseEntity<CartResponse> removeItem(
            @RequestHeader("X-User-Id") String userId,
            @PathVariable String productId) {

        Cart cart = cartUseCase.removeItem(userId, productId);
        return ResponseEntity.ok(toResponse(cart, userId));
    }

    @DeleteMapping
    @Operation(summary = "Clear entire cart")
    public ResponseEntity<Void> clearCart(@RequestHeader("X-User-Id") String userId) {
        cartUseCase.clearCart(userId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/ttl")
    @Operation(summary = "Get cart time-to-live in seconds")
    public ResponseEntity<Long> getCartTtl(@RequestHeader("X-User-Id") String userId) {
        Long ttl = cartUseCase.getCartTtl(userId);
        return ResponseEntity.ok(ttl != null ? ttl : 0L);
    }

    private CartResponse toResponse(Cart cart, String userId) {
        List<CartItemResponse> items = cart.getItemsList().stream()
                .map(item -> CartItemResponse.builder()
                        .productId(item.getProductId())
                        .productName(item.getProductName())
                        .productSku(item.getProductSku())
                        .price(item.getPrice())
                        .quantity(item.getQuantity())
                        .subtotal(item.getSubtotal())
                        .imageUrl(item.getImageUrl())
                        .addedAt(item.getAddedAt())
                        .build())
                .collect(Collectors.toList());

        Long ttl = cartUseCase.getCartTtl(userId);

        return CartResponse.builder()
                .userId(cart.getUserId())
                .items(items)
                .totalItems(cart.getTotalItems())
                .totalPrice(cart.getTotalPrice())
                .updatedAt(cart.getUpdatedAt())
                .expiresAt(cart.getExpiresAt())
                .ttlSeconds(ttl)
                .build();
    }
}
