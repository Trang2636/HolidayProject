package com.library_management_system.repository;

import com.library_management_system.entity.ReturnSlip;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;

@Repository
public interface ReturnSlipRepository extends JpaRepository<ReturnSlip, Long> {

    boolean existsByBorrowSlipId(Long borrowId);

    long countByReturnDate(LocalDate returnDate);
}
