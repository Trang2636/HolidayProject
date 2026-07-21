package com.library_management_system.dto.returnslip;

import com.library_management_system.enums.ReturnStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
public class ReturnRequest {

    @NotNull(message = "Mã phiếu mượn không được để trống")
    private Long borrowId;

    @NotNull(message = "Ngày trả không được để trống")
    @PastOrPresent(message = "Ngày trả không được là ngày trong tương lai")
    private LocalDate returnDate;

    @NotNull(message = "Tình trạng sách không được để trống")
    private ReturnStatus status;

    // Tiền phạt (nếu có, tính toán thêm ở Service)
    private BigDecimal fineAmount;

    private String note;

}
