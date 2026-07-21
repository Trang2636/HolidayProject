package com.library_management_system.repository;

import com.library_management_system.entity.BorrowSlip;
import com.library_management_system.enums.BorrowStatus;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface BorrowSlipRepository extends JpaRepository<BorrowSlip, Long> {

    long countByBorrowDate(LocalDate borrowDate);

    long countByStatus(BorrowStatus status);

    List<BorrowSlip> findByOrderByCreatedAtDesc(Pageable pageable);
}
