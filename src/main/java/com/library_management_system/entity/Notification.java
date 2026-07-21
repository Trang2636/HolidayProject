package com.library_management_system.entity;

import com.library_management_system.enums.NotificationStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "notifications")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Notification extends BaseEntity {

    @NotBlank(message = "{notification.title.notblank}")
    @Column(name = "title", nullable = false, length = 255)
    private String title;

    @Column(name = "content", columnDefinition = "TEXT")
    private String content;

    @NotBlank(message = "{notification.receiver.notblank}")
    @Column(name = "receiver", nullable = false)
    private String receiver;

    @NotNull(message = "{notification.sendDate.notnull}")
    @Column(name = "send_date", nullable = false)
    private LocalDateTime sendDate;

    @NotNull(message = "{notification.status.notnull}")
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private NotificationStatus status;
}
