package com.library_management_system.entity;

import com.library_management_system.enums.UserStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "employees")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Employee extends BaseEntity {

    @NotNull(message = "{employee.user.notnull}")
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", unique = true, nullable = false)
    private User user;

    @NotBlank(message = "{employee.fullName.notblank}")
    @Size(max = 150, message = "{employee.fullName.size}")
    @Column(name = "full_name", nullable = false, length = 150)
    private String fullName;

    @NotBlank(message = "{employee.phone.notblank}")
    @Size(max = 15, message = "{employee.phone.size}")
    @Column(name = "phone", nullable = false, length = 15)
    private String phone;

    @NotBlank(message = "{employee.email.notblank}")
    @Email(message = "{employee.email.invalid}")
    @Size(max = 100, message = "{employee.email.size}")
    @Column(name = "email", unique = true, nullable = false, length = 100)
    private String email;

    @Size(max = 255, message = "{employee.address.size}")
    @Column(name = "address", length = 255)
    private String address;

    @Size(max = 100, message = "{employee.position.size}")
    @Column(name = "position", length = 100)
    private String position;

    @NotNull(message = "{employee.status.notnull}")
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private UserStatus status;
}
