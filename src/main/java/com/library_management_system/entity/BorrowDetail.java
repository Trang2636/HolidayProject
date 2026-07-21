package com.library_management_system.entity;

import com.library_management_system.enums.ReturnStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Entity
@Table(name = "borrow_details")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BorrowDetail extends BaseEntity {

    @NotNull(message = "{borrowDetail.borrow.notnull}")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "borrow_id", nullable = false)
    private BorrowSlip borrowSlip;

    @NotNull(message = "{borrowDetail.book.notnull}")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "book_id", nullable = false)
    private Book book;

    @Enumerated(EnumType.STRING)
    @Column(name = "return_status", length = 20)
    private ReturnStatus returnStatus;
}
