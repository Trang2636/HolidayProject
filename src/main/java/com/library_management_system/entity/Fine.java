package com.library_management_system.entity;

import com.library_management_system.enums.FineStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "fines")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Fine extends BaseEntity {

    @NotNull(message = "{fine.borrow.notnull}")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "borrow_id", nullable = false)
    private BorrowSlip borrowSlip;

    @NotBlank(message = "{fine.reason.notblank}")
    @Column(name = "reason", nullable = false, length = 255)
    private String reason;

    @NotNull(message = "{fine.amount.notnull}")
    @DecimalMin(value = "0.0", inclusive = false, message = "{fine.amount.min}")
    @Column(name = "amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @NotNull(message = "{fine.paymentStatus.notnull}")
    @Enumerated(EnumType.STRING)
    @Column(name = "payment_status", nullable = false, length = 20)
    private FineStatus paymentStatus;
}
