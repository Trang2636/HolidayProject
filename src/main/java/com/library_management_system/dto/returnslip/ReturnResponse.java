package com.library_management_system.dto.returnslip;

import com.library_management_system.enums.ReturnStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReturnResponse {

    private Long id;
    private Long borrowId;
    private String readerName;
    private LocalDate returnDate;
    private BigDecimal fineAmount;
    private ReturnStatus status;
    private LocalDateTime createdAt;

}
