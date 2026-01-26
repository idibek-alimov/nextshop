package tj.nextshop.inventory.adapter.in.messaging;

import tj.nextshop.inventory.application.port.in.StockReservationUseCase;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderEventConsumer {

    private final StockReservationUseCase reservationUseCase;
    private final ObjectMapper objectMapper;

    @KafkaListener(
            topics = "order-events",
            groupId = "inventory-service-order-group",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void consumeOrderEvent(String message, Acknowledgment acknowledgment) {
        try {
            log.info("Received order event: {}", message);

            JsonNode event = objectMapper.readTree(message);
            String eventType = event.get("eventType").asText();

            switch (eventType) {
                case "ORDER_CANCELLED":
                case "ORDER_FAILED":
                    String orderId = event.get("orderId").asText();
                    // Release all reservations for this order
                    reservationUseCase.getReservationsByOrderId(orderId).forEach(reservation -> {
                        reservationUseCase.releaseReservation(reservation.getReservationId());
                    });
                    log.info("Released reservations for cancelled/failed order: {}", orderId);
                    break;

                case "ORDER_CONFIRMED":
                    String confirmedOrderId = event.get("orderId").asText();
                    // Confirm all reservations
                    reservationUseCase.getReservationsByOrderId(confirmedOrderId).forEach(reservation -> {
                        reservationUseCase.confirmReservation(reservation.getReservationId());
                    });
                    log.info("Confirmed reservations for order: {}", confirmedOrderId);
                    break;
            }

            acknowledgment.acknowledge();
        } catch (Exception e) {
            log.error("Error processing order event", e);
            // Don't acknowledge - will be retried
        }
    }
}