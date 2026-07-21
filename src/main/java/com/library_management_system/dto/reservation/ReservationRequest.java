package com.library_management_system.dto.reservation;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class ReservationRequest {

    @NotNull(message = "Mã độc giả không được để trống")
    private Long readerId;

    @NotNull(message = "Mã sách không được để trống")
    private Long bookId;

    @NotNull(message = "Ngày đặt trước không được để trống")
    private LocalDate reservationDate;

}
