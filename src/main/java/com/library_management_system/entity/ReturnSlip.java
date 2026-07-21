package com.library_management_system.entity;

import com.library_management_system.enums.ReturnStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "return_slips")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReturnSlip extends BaseEntity {

    @NotNull(message = "{return.borrow.notnull}")
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "borrow_id", nullable = false, unique = true)
    private BorrowSlip borrowSlip;

    @NotNull(message = "{return.returnDate.notnull}")
    @Column(name = "return_date", nullable = false)
    private LocalDate returnDate;

    @DecimalMin(value = "0.0", message = "{return.fineAmount.min}")
    @Column(name = "fine_amount", precision = 12, scale = 2)
    private BigDecimal fineAmount;

    @NotNull(message = "{return.status.notnull}")
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private ReturnStatus status;
}
