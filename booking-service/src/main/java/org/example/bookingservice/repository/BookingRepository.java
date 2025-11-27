package org.example.bookingservice.repository;

import jakarta.transaction.Transactional;
import org.example.bookingservice.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {
    // поиск истекших неотмененных броней
    @Query("SELECT b FROM Booking b WHERE b.endTime <= CURRENT_TIMESTAMP AND b.status.statusId = 1")
    List<Booking> findExpiredBookings();

    // пометка истекших неотмененных броней как завершенных
    @Modifying
    @Transactional
    @Query("UPDATE Booking b SET b.status.statusId = 3 WHERE b.endTime <= CURRENT_TIMESTAMP AND b.status.statusId = 1")
    int markExpiredBookingsAsCompleted();

    @Query("SELECT COUNT(b) > 0 FROM Booking b WHERE b.userId = :userId AND b.place.room.location.locationId = :locationId AND b.status.statusId = 2")
    boolean hasUserCompletedBooking(Long userId, Long locationId);
}
