package com.library_management_system.dto.reader;

import com.library_management_system.enums.Gender;
import com.library_management_system.enums.UserStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReaderResponse {

    private Long id;
    private Long userId;
    private String username;
    private String fullName;
    private Gender gender;
    private LocalDate birthday;
    private String phone;
    private String email;
    private String address;
    private UserStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

}
