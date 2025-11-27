package org.example.bookingservice.repository;

import org.example.bookingservice.entity.Room;
import org.example.bookingservice.entity.WorkPlace;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface WorkPlaceRepository extends JpaRepository<WorkPlace, Long> {
    Optional<Room> findRoomByPlaceId(Long placeId);
}
