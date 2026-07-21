package com.library_management_system.dto.borrow;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
public class BorrowRequest {

    @NotNull(message = "Mã độc giả không được để trống")
    private Long readerId;

    @NotNull(message = "Ngày mượn không được để trống")
    private LocalDate borrowDate;

    @NotNull(message = "Ngày hẹn trả không được để trống")
    @Future(message = "Ngày hẹn trả phải là ngày trong tương lai")
    private LocalDate dueDate;

    @NotEmpty(message = "Danh sách sách mượn không được để trống")
    @Size(max = 5, message = "Tối đa 5 cuốn sách mỗi phiếu mượn")
    private List<Long> bookIds;

}
