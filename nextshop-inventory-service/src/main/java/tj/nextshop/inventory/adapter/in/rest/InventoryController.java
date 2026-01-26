package tj.nextshop.inventory.adapter.in.rest;


import tj.nextshop.inventory.adapter.in.rest.dto.*;
import tj.nextshop.inventory.application.port.in.InventoryUseCase;
import tj.nextshop.inventory.application.port.in.StockReservationUseCase;
import tj.nextshop.inventory.domain.model.Inventory;
import tj.nextshop.inventory.domain.model.Reservation;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/inventory")
@RequiredArgsConstructor
@Tag(name = "Inventory", description = "Stock management and reservation endpoints")
public class InventoryController {

    private final InventoryUseCase inventoryUseCase;
    private final StockReservationUseCase reservationUseCase;

    @GetMapping("/product/{productId}")
    @Operation(summary = "Get inventory by product ID")
    public ResponseEntity<StockCheckResponse.StockInfo> getInventory(@PathVariable String productId) {
        Inventory inventory = inventoryUseCase.getInventoryByProductId(productId);
        return ResponseEntity.ok(toStockInfo(inventory));
    }

    @PostMapping("/check-availability")
    @Operation(summary = "Check stock availability for multiple products")
    public ResponseEntity<StockCheckResponse> checkAvailability(@Valid @RequestBody StockCheckRequest request) {
        List<Inventory> inventories = inventoryUseCase.checkAvailability(request.getProductIds());

        List<StockCheckResponse.StockInfo> stocks = inventories.stream()
                .map(this::toStockInfo)
                .collect(Collectors.toList());

        return ResponseEntity.ok(new StockCheckResponse(stocks));
    }

    @PostMapping("/reserve")
    @SecurityRequirement(name = "Bearer Authentication")
    @Operation(summary = "Reserve stock for an order")
    public ResponseEntity<ReservationResponse> reserveStock(@Valid @RequestBody ReserveStockRequest request) {
        Reservation reservation = reservationUseCase.reserveStock(
                request.getOrderId(),
                request.getProductId(),
                request.getQuantity()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(reservation));
    }

    @PostMapping("/release")
    @SecurityRequirement(name = "Bearer Authentication")
    @Operation(summary = "Release stock reservation")
    public ResponseEntity<String> releaseReservation(@Valid @RequestBody ReleaseStockRequest request) {
        reservationUseCase.releaseReservation(request.getReservationId());
        return ResponseEntity.ok("Reservation released successfully");
    }

    @PostMapping("/confirm/{reservationId}")
    @SecurityRequirement(name = "Bearer Authentication")
    @Operation(summary = "Confirm stock reservation")
    public ResponseEntity<String> confirmReservation(@PathVariable String reservationId) {
        reservationUseCase.confirmReservation(reservationId);
        return ResponseEntity.ok("Reservation confirmed successfully");
    }

    @GetMapping("/reservations/order/{orderId}")
    @SecurityRequirement(name = "Bearer Authentication")
    @Operation(summary = "Get reservations by order ID")
    public ResponseEntity<List<ReservationResponse>> getReservationsByOrder(@PathVariable String orderId) {
        List<Reservation> reservations = reservationUseCase.getReservationsByOrderId(orderId);
        List<ReservationResponse> response = reservations.stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(response);
    }

    @PutMapping("/product/{productId}/restock")
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "Bearer Authentication")
    @Operation(summary = "Restock product (Admin only)")
    public ResponseEntity<StockCheckResponse.StockInfo> restockProduct(
            @PathVariable String productId,
            @RequestParam Integer quantity) {
        Inventory inventory = inventoryUseCase.restockProduct(productId, quantity);
        return ResponseEntity.ok(toStockInfo(inventory));
    }

    @GetMapping("/low-stock")
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "Bearer Authentication")
    @Operation(summary = "Get low stock items (Admin only)")
    public ResponseEntity<StockCheckResponse> getLowStockItems() {
        List<Inventory> lowStockItems = inventoryUseCase.getLowStockItems();

        List<StockCheckResponse.StockInfo> stocks = lowStockItems.stream()
                .map(this::toStockInfo)
                .collect(Collectors.toList());

        return ResponseEntity.ok(new StockCheckResponse(stocks));
    }

    private StockCheckResponse.StockInfo toStockInfo(Inventory inventory) {
        return StockCheckResponse.StockInfo.builder()
                .productId(inventory.getProductId())
                .totalQuantity(inventory.getQuantity())
                .availableQuantity(inventory.getAvailableQuantity())
                .reservedQuantity(inventory.getReservedQuantity())
                .inStock(inventory.getAvailableQuantity() > 0)
                .lowStock(inventory.isLowStock())
                .build();
    }

    private ReservationResponse toResponse(Reservation reservation) {
        return ReservationResponse.builder()
                .reservationId(reservation.getReservationId())
                .orderId(reservation.getOrderId())
                .productId(reservation.getProductId())
                .quantity(reservation.getQuantity())
                .status(reservation.getStatus().name())
                .expiresAt(reservation.getExpiresAt())
                .createdAt(reservation.getCreatedAt())
                .build();
    }
}
