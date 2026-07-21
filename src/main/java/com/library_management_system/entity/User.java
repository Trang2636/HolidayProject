package com.library_management_system.entity;

import com.library_management_system.enums.Role;
import com.library_management_system.enums.UserStatus;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "users") // Đặt là "users" để tránh trùng từ khóa "user" trong SQL
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User extends BaseEntity {

    @NotBlank(message = "{user.username.notblank}")
    @Size(max = 50, message = "{user.username.size}")
    @Column(name = "username", unique = true, nullable = false, length = 50)
    private String username;

    @NotBlank(message = "{user.password.notblank}")
    @Size(max = 255, message = "{user.password.size}")
    @Column(name = "password", nullable = false)
    private String password;

    @NotNull(message = "{user.role.notnull}")
    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false, length = 20)
    private Role role;

    @NotNull(message = "{user.status.notnull}")
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private UserStatus status;

    // Quan hệ 1-1 với hồ sơ Độc giả. Nếu User bị xóa, Reader cũng sẽ bị xóa.
    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Reader reader;

    // Quan hệ 1-1 với hồ sơ Nhân viên (Admin/Librarian). Nếu User bị xóa, Employee cũng sẽ bị xóa.
    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Employee employee;

}
