package com.library_management_system.entity;

import com.library_management_system.enums.BorrowStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "borrow_slips")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BorrowSlip extends BaseEntity {

    @NotNull(message = "{borrow.reader.notnull}")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reader_id", nullable = false)
    private Reader reader;

    @NotNull(message = "{borrow.borrowDate.notnull}")
    @Column(name = "borrow_date", nullable = false)
    private LocalDate borrowDate;

    @NotNull(message = "{borrow.dueDate.notnull}")
    @Column(name = "due_date", nullable = false)
    private LocalDate dueDate;

    @NotNull(message = "{borrow.status.notnull}")
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private BorrowStatus status;

    @OneToMany(mappedBy = "borrowSlip", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<BorrowDetail> borrowDetails = new ArrayList<>();

    @OneToMany(mappedBy = "borrowSlip", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<Fine> fines = new ArrayList<>();

    @OneToOne(mappedBy = "borrowSlip", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private ReturnSlip returnSlip;
}
