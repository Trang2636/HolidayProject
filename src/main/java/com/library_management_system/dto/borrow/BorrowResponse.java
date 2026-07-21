package com.library_management_system.dto.borrow;

import com.library_management_system.enums.BorrowStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BorrowResponse {

    private Long id;

    private Long readerId;
    private String readerName;

    private LocalDate borrowDate;
    private LocalDate dueDate;
    private BorrowStatus status;

    private List<BorrowDetailResponse> borrowDetails;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

}
