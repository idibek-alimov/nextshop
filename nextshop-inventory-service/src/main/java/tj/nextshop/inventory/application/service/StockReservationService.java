package tj.nextshop.inventory.application.service;

import tj.nextshop.inventory.adapter.out.persistence.ReservationJpaRepository;
import tj.nextshop.inventory.adapter.out.persistence.entity.OutboxEntity;
import tj.nextshop.inventory.adapter.out.persistence.entity.ReservationEntity;
import tj.nextshop.inventory.application.port.in.StockReservationUseCase;
import tj.nextshop.inventory.application.port.out.CacheRepository;
import tj.nextshop.inventory.application.port.out.InventoryRepository;
import tj.nextshop.inventory.application.port.out.OutboxRepository;
import tj.nextshop.inventory.domain.event.StockReleasedEvent;
import tj.nextshop.inventory.domain.event.StockReservedEvent;
import tj.nextshop.inventory.domain.exception.InsufficientStockException;
import tj.nextshop.inventory.domain.exception.InventoryNotFoundException;
import tj.nextshop.inventory.domain.model.Inventory;
import tj.nextshop.inventory.domain.model.Reservation;
import tj.nextshop.inventory.domain.model.ReservationStatus;
import tj.nextshop.common.util.JsonUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class StockReservationService implements StockReservationUseCase {

    private final InventoryRepository inventoryRepository;
    private final ReservationJpaRepository reservationRepository;
    private final OutboxRepository outboxRepository;
    private final CacheRepository cacheRepository;

    private static final int RESERVATION_TIMEOUT_MINUTES = 30;
    private static final String CACHE_KEY_PREFIX = "stock:";

    @Override
    @Transactional
    public Reservation reserveStock(String orderId, String productId, Integer quantity) {
        log.info("Reserving stock for order: {}, product: {}, quantity: {}",
                orderId, productId, quantity);

        // Get inventory with optimistic lock
        Inventory inventory = inventoryRepository.findByProductIdWithLock(productId)
                .orElseThrow(() -> new InventoryNotFoundException(productId));

        // Check availability
        if (!inventory.canReserve(quantity)) {
            throw new InsufficientStockException(productId, quantity, inventory.getAvailableQuantity());
        }

        // Reserve stock
        inventory.reserve(quantity);
        inventoryRepository.save(inventory);

        // Create reservation
        String reservationId = UUID.randomUUID().toString();
        LocalDateTime expiresAt = LocalDateTime.now().plusMinutes(RESERVATION_TIMEOUT_MINUTES);

        ReservationEntity reservationEntity = ReservationEntity.builder()
                .reservationId(reservationId)
                .orderId(orderId)
                .productId(productId)
                .quantity(quantity)
                .status(ReservationStatus.RESERVED)
                .expiresAt(expiresAt)
                .createdAt(LocalDateTime.now())
                .build();

        reservationEntity = reservationRepository.save(reservationEntity);

        // Update cache
        cacheRepository.delete(CACHE_KEY_PREFIX + productId);

        // Save to outbox
        StockReservedEvent event = StockReservedEvent.builder()
                .reservationId(reservationId)
                .orderId(orderId)
                .productId(productId)
                .quantity(quantity)
                .reservedAt(LocalDateTime.now())
                .build();

        saveToOutbox(orderId, "STOCK_RESERVED", event);

        log.info("Stock reserved successfully: {}", reservationId);

        return Reservation.builder()
                .id(reservationEntity.getId())
                .reservationId(reservationId)
                .orderId(orderId)
                .productId(productId)
                .quantity(quantity)
                .status(ReservationStatus.RESERVED)
                .expiresAt(expiresAt)
                .createdAt(reservationEntity.getCreatedAt())
                .build();
    }

    @Override
    @Transactional
    public void releaseReservation(String reservationId) {
        log.info("Releasing reservation: {}", reservationId);

        ReservationEntity reservation = reservationRepository.findByReservationId(reservationId)
                .orElseThrow(() -> new RuntimeException("Reservation not found: " + reservationId));

        if (reservation.getStatus() != ReservationStatus.RESERVED) {
            log.warn("Reservation already released or confirmed: {}", reservationId);
            return;
        }

        // Release stock
        Inventory inventory = inventoryRepository.findByProductIdWithLock(reservation.getProductId())
                .orElseThrow(() -> new InventoryNotFoundException(reservation.getProductId()));

        inventory.release(reservation.getQuantity());
        inventoryRepository.save(inventory);

        // Update reservation
        reservation.setStatus(ReservationStatus.RELEASED);
        reservation.setReleasedAt(LocalDateTime.now());
        reservationRepository.save(reservation);

        // Update cache
        cacheRepository.delete(CACHE_KEY_PREFIX + reservation.getProductId());

        // Save to outbox
        StockReleasedEvent event = StockReleasedEvent.builder()
                .reservationId(reservationId)
                .orderId(reservation.getOrderId())
                .productId(reservation.getProductId())
                .quantity(reservation.getQuantity())
                .releasedAt(LocalDateTime.now())
                .build();

        saveToOutbox(reservation.getOrderId(), "STOCK_RELEASED", event);

        log.info("Reservation released successfully: {}", reservationId);
    }

    @Override
    @Transactional
    public void confirmReservation(String reservationId) {
        log.info("Confirming reservation: {}", reservationId);

        ReservationEntity reservation = reservationRepository.findByReservationId(reservationId)
                .orElseThrow(() -> new RuntimeException("Reservation not found: " + reservationId));

        if (reservation.getStatus() != ReservationStatus.RESERVED) {
            log.warn("Reservation already released or confirmed: {}", reservationId);
            return;
        }

        // Confirm stock deduction
        Inventory inventory = inventoryRepository.findByProductIdWithLock(reservation.getProductId())
                .orElseThrow(() -> new InventoryNotFoundException(reservation.getProductId()));

        inventory.confirm(reservation.getQuantity());
        inventoryRepository.save(inventory);

        // Update reservation
        reservation.setStatus(ReservationStatus.CONFIRMED);
        reservationRepository.save(reservation);

        // Update cache
        cacheRepository.delete(CACHE_KEY_PREFIX + reservation.getProductId());

        log.info("Reservation confirmed successfully: {}", reservationId);
    }

    @Override
    public List<Reservation> getReservationsByOrderId(String orderId) {
        log.debug("Getting reservations for order: {}", orderId);
        return reservationRepository.findByOrderId(orderId).stream()
                .map(entity -> Reservation.builder()
                        .id(entity.getId())
                        .reservationId(entity.getReservationId())
                        .orderId(entity.getOrderId())
                        .productId(entity.getProductId())
                        .quantity(entity.getQuantity())
                        .status(entity.getStatus())
                        .expiresAt(entity.getExpiresAt())
                        .createdAt(entity.getCreatedAt())
                        .releasedAt(entity.getReleasedAt())
                        .build())
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void releaseExpiredReservations() {
        log.info("Releasing expired reservations");

        List<ReservationEntity> expired = reservationRepository.findExpiredReservations(
                ReservationStatus.RESERVED, LocalDateTime.now());

        for (ReservationEntity reservation : expired) {
            try {
                releaseReservation(reservation.getReservationId());
            } catch (Exception e) {
                log.error("Failed to release expired reservation: {}",
                        reservation.getReservationId(), e);
            }
        }

        log.info("Released {} expired reservations", expired.size());
    }

    private void saveToOutbox(String aggregateId, String eventType, Object event) {
        OutboxEntity outboxEntity = OutboxEntity.builder()
                .aggregateId(aggregateId)
                .aggregateType("RESERVATION")
                .eventType(eventType)
                .payload(JsonUtil.toJson(event))
                .createdAt(LocalDateTime.now())
                .status("PENDING")
                .retryCount(0)
                .build();

        outboxRepository.save(outboxEntity);
    }
}
