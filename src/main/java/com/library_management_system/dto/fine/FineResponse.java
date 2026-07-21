package com.library_management_system.dto.fine;

import com.library_management_system.enums.FineStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FineResponse {

    private Long id;
    private Long borrowId;
    private String readerName;
    private String reason;
    private BigDecimal amount;
    private FineStatus paymentStatus;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

}
