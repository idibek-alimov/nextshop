package tj.nextshop.cart.application.service;

import tj.nextshop.cart.application.port.in.CartUseCase;
import tj.nextshop.cart.application.port.out.CartRepository;
import tj.nextshop.cart.application.port.out.EventPublisher;
import tj.nextshop.cart.domain.event.CartUpdatedEvent;
import tj.nextshop.cart.domain.exception.InvalidQuantityException;
import tj.nextshop.cart.domain.model.Cart;
import tj.nextshop.cart.domain.model.CartItem;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class CartService implements CartUseCase {

    private final CartRepository cartRepository;
    private final EventPublisher eventPublisher;

    @Value("${cart.redis.max-items:100}")
    private int maxItems;

    @Override
    public Cart getCart(String userId) {
        log.debug("Getting cart for user: {}", userId);

        return cartRepository.findByUserId(userId)
                .orElseGet(() -> {
                    Cart newCart = new Cart();
                    newCart.setUserId(userId);
                    newCart.setCreatedAt(LocalDateTime.now());
                    newCart.setUpdatedAt(LocalDateTime.now());
                    return newCart;
                });
    }

    @Override
    public Cart addItem(String userId, CartItem item) {
        log.info("Adding item to cart: user={}, product={}, quantity={}",
                userId, item.getProductId(), item.getQuantity());

        validateQuantity(item.getQuantity());

        Cart cart = getCart(userId);

        // Check max items limit
        if (!cart.getItems().containsKey(item.getProductId()) &&
                cart.getItems().size() >= maxItems) {
            throw new IllegalStateException("Cart has reached maximum items limit: " + maxItems);
        }

        cart.addItem(item);
        cartRepository.save(cart);

        // Publish event
        publishCartEvent(cart, "ITEM_ADDED", item.getProductId());

        log.info("Item added to cart successfully: user={}, totalItems={}",
                userId, cart.getTotalItems());

        return cart;
    }

    @Override
    public Cart updateItemQuantity(String userId, String productId, Integer quantity) {
        log.info("Updating item quantity: user={}, product={}, quantity={}",
                userId, productId, quantity);

        validateQuantity(quantity);

        Cart cart = getCart(userId);

        if (!cart.getItems().containsKey(productId)) {
            throw new IllegalArgumentException("Product not found in cart: " + productId);
        }

        cart.updateItemQuantity(productId, quantity);
        cartRepository.save(cart);

        // Publish event
        publishCartEvent(cart, "ITEM_UPDATED", productId);

        log.info("Item quantity updated: user={}, product={}, newQuantity={}",
                userId, productId, quantity);

        return cart;
    }

    @Override
    public Cart removeItem(String userId, String productId) {
        log.info("Removing item from cart: user={}, product={}", userId, productId);

        Cart cart = getCart(userId);
        cart.removeItem(productId);

        if (cart.isEmpty()) {
            cartRepository.deleteByUserId(userId);
        } else {
            cartRepository.save(cart);
        }

        // Publish event
        publishCartEvent(cart, "ITEM_REMOVED", productId);

        log.info("Item removed from cart: user={}, product={}", userId, productId);

        return cart;
    }

    @Override
    public void clearCart(String userId) {
        log.info("Clearing cart for user: {}", userId);

        cartRepository.deleteByUserId(userId);

        // Publish event
        CartUpdatedEvent event = CartUpdatedEvent.builder()
                .userId(userId)
                .totalItems(0)
                .totalPrice(null)
                .action("CART_CLEARED")
                .updatedAt(LocalDateTime.now())
                .build();

        eventPublisher.publishCartUpdated(event);

        log.info("Cart cleared for user: {}", userId);
    }

    @Override
    public Long getCartTtl(String userId) {
        return cartRepository.getTimeToLive(userId);
    }

    private void validateQuantity(Integer quantity) {
        if (quantity == null || quantity < 1 || quantity > 999) {
            throw new InvalidQuantityException(quantity);
        }
    }

    private void publishCartEvent(Cart cart, String action, String productId) {
        CartUpdatedEvent event = CartUpdatedEvent.builder()
                .userId(cart.getUserId())
                .totalItems(cart.getTotalItems())
                .totalPrice(cart.getTotalPrice())
                .action(action)
                .productId(productId)
                .updatedAt(cart.getUpdatedAt())
                .build();

        eventPublisher.publishCartUpdated(event);
    }
}
