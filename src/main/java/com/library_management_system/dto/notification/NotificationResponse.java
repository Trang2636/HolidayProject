package com.library_management_system.dto.notification;

import com.library_management_system.enums.NotificationStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationResponse {

    private Long id;
    private String title;
    private String content;
    private String receiver;
    private LocalDateTime sendDate;
    private NotificationStatus status;
    private LocalDateTime createdAt;

}
