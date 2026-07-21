package com.library_management_system.dto.notification;

import com.library_management_system.enums.NotificationStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class NotificationRequest {

    @NotBlank(message = "Tiêu đề thông báo không được để trống")
    private String title;

    @NotBlank(message = "Nội dung thông báo không được để trống")
    private String content;

    @NotBlank(message = "Người nhận không được để trống")
    private String receiver;

    @NotNull(message = "Thời gian gửi không được để trống")
    private LocalDateTime sendDate;

}
