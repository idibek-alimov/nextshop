package tj.nextshop.inventory.config;

import tj.nextshop.inventory.application.port.in.StockReservationUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.Scheduled;

@Slf4j
@Configuration
@RequiredArgsConstructor
public class SchedulerConfig {

    private final StockReservationUseCase reservationUseCase;

    @Scheduled(fixedDelay = 300000) // Every 5 minutes
    public void releaseExpiredReservations() {
        try {
            reservationUseCase.releaseExpiredReservations();
        } catch (Exception e) {
            log.error("Error releasing expired reservations", e);
        }
    }
}