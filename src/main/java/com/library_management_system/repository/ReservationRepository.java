package com.library_management_system.repository;

import com.library_management_system.entity.Reservation;
import com.library_management_system.enums.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    boolean existsByReaderIdAndBookIdAndStatus(Long readerId, Long bookId, ReservationStatus status);
}
