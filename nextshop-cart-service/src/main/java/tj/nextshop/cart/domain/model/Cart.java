package tj.nextshop.cart.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Data
@Builder
@AllArgsConstructor
public class Cart implements Serializable {
    private static final long serialVersionUID = 1L;

    private String userId;
    private Map<String, CartItem> items;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime expiresAt;

    public Cart() {
        this.items = new HashMap<>();
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    public void addItem(CartItem item) {
        String productId = item.getProductId();

        if (items.containsKey(productId)) {
            CartItem existing = items.get(productId);
            existing.setQuantity(existing.getQuantity() + item.getQuantity());
            existing.setUpdatedAt(LocalDateTime.now());
        } else {
            item.setAddedAt(LocalDateTime.now());
            item.setUpdatedAt(LocalDateTime.now());
            items.put(productId, item);
        }

        this.updatedAt = LocalDateTime.now();
    }

    public void removeItem(String productId) {
        items.remove(productId);
        this.updatedAt = LocalDateTime.now();
    }

    public void updateItemQuantity(String productId, Integer quantity) {
        CartItem item = items.get(productId);
        if (item != null) {
            item.setQuantity(quantity);
            item.setUpdatedAt(LocalDateTime.now());
            this.updatedAt = LocalDateTime.now();
        }
    }

    public void clear() {
        items.clear();
        this.updatedAt = LocalDateTime.now();
    }

    public Integer getTotalItems() {
        return items.values().stream()
                .mapToInt(CartItem::getQuantity)
                .sum();
    }

    public BigDecimal getTotalPrice() {
        return items.values().stream()
                .map(CartItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public List<CartItem> getItemsList() {
        return new ArrayList<>(items.values());
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }
}
