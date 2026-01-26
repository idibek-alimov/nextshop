package tj.nextshop.inventory.adapter.out.persistence;


import tj.nextshop.inventory.adapter.out.persistence.entity.ReservationEntity;
import tj.nextshop.inventory.domain.model.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ReservationJpaRepository extends JpaRepository<ReservationEntity, Long> {

    Optional<ReservationEntity> findByReservationId(String reservationId);

    List<ReservationEntity> findByOrderId(String orderId);

    List<ReservationEntity> findByProductIdAndStatus(String productId, ReservationStatus status);

    @Query("SELECT r FROM ReservationEntity r WHERE r.status = :status AND r.expiresAt < :now")
    List<ReservationEntity> findExpiredReservations(
            @Param("status") ReservationStatus status,
            @Param("now") LocalDateTime now);
}