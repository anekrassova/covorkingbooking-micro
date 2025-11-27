package org.example.bookingservice.repository;

import org.example.bookingservice.entity.WorkPlaceStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface WorkPlaceStatusRepository extends JpaRepository<WorkPlaceStatus, Long> {}
