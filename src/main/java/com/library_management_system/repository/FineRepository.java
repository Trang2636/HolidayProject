package com.library_management_system.repository;

import com.library_management_system.entity.Fine;
import com.library_management_system.enums.FineStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;

@Repository
public interface FineRepository extends JpaRepository<Fine, Long> {

    long countByPaymentStatus(FineStatus status);

    java.util.List<Fine> findByPaymentStatus(FineStatus status);
}
