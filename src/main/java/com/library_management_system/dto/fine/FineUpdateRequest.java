package com.library_management_system.dto.fine;

import com.library_management_system.enums.FineStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class FineUpdateRequest {

    @NotNull(message = "Mã phiếu mượn không được để trống")
    private Long borrowId;

    @NotBlank(message = "Lý do phạt không được để trống")
    private String reason;

    @NotNull(message = "Số tiền phạt không được để trống")
    @DecimalMin(value = "0.01", message = "Số tiền phạt phải lớn hơn 0")
    private BigDecimal amount;

    @NotNull(message = "Trạng thái không được để trống")
    private FineStatus paymentStatus;

}
