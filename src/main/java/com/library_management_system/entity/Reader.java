package com.library_management_system.entity;

import com.library_management_system.enums.Gender;
import com.library_management_system.enums.UserStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "readers")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Reader extends BaseEntity {

    @NotNull(message = "{reader.user.notnull}")
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", unique = true, nullable = false)
    private User user;

    @NotBlank(message = "{reader.fullName.notblank}")
    @Size(max = 150, message = "{reader.fullName.size}")
    @Column(name = "full_name", nullable = false, length = 150)
    private String fullName;

    @Enumerated(EnumType.STRING)
    @Column(name = "gender", length = 10)
    private Gender gender;

    @Column(name = "birthday")
    private LocalDate birthday;

    @NotBlank(message = "{reader.phone.notblank}")
    @Size(max = 15, message = "{reader.phone.size}")
    @Column(name = "phone", nullable = false, length = 15)
    private String phone;

    @NotBlank(message = "{reader.email.notblank}")
    @Email(message = "{reader.email.invalid}")
    @Size(max = 100, message = "{reader.email.size}")
    @Column(name = "email", unique = true, nullable = false, length = 100)
    private String email;

    @Size(max = 255, message = "{reader.address.size}")
    @Column(name = "address", length = 255)
    private String address;

    @NotNull(message = "{reader.status.notnull}")
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private UserStatus status;

    @OneToMany(mappedBy = "reader", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<BorrowSlip> borrowSlips = new ArrayList<>();

    @OneToMany(mappedBy = "reader", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<Reservation> reservations = new ArrayList<>();
}
