package com.library_management_system.repository;

import com.library_management_system.entity.Reader;
import com.library_management_system.enums.UserStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ReaderRepository extends JpaRepository<Reader, Long> {

    Optional<Reader> findByUserId(Long userId);

    Optional<Reader> findByEmail(String email);

    boolean existsByEmail(String email);

    boolean existsByPhone(String phone);

    Page<Reader> findByStatus(UserStatus status, Pageable pageable);

    Page<Reader> findByFullNameContainingIgnoreCase(String fullName, Pageable pageable);

}
