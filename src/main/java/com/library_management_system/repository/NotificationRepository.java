package com.library_management_system.repository;

import com.library_management_system.entity.Notification;
import com.library_management_system.enums.NotificationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    long countByStatus(NotificationStatus status);
}
