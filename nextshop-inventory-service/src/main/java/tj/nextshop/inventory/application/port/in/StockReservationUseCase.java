package tj.nextshop.inventory.application.port.in;


import tj.nextshop.inventory.domain.model.Reservation;

import java.util.List;

public interface StockReservationUseCase {

    Reservation reserveStock(String orderId, String productId, Integer quantity);

    void releaseReservation(String reservationId);

    void confirmReservation(String reservationId);

    List<Reservation> getReservationsByOrderId(String orderId);

    void releaseExpiredReservations();
}