package com.library_management_system.dto.auth;

import com.library_management_system.enums.Role;
import com.library_management_system.enums.UserStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginResponse {

    private Long id;
    private String username;
    private Role role;
    private UserStatus status;
    private String fullName;

}
