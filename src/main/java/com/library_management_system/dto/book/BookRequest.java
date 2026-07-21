package com.library_management_system.dto.book;

import com.library_management_system.enums.BookStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class BookRequest {

    @NotBlank(message = "ISBN không được để trống")
    @Size(max = 20, message = "ISBN không vượt quá 20 ký tự")
    private String isbn;

    @NotBlank(message = "Tiêu đề sách không được để trống")
    @Size(max = 255, message = "Tiêu đề không vượt quá 255 ký tự")
    private String title;

    @NotNull(message = "Số lượng không được để trống")
    @Min(value = 1, message = "Số lượng phải lớn hơn 0")
    private Integer quantity;

    @NotNull(message = "Giá sách không được để trống")
    @DecimalMin(value = "0.01", message = "Giá sách phải lớn hơn 0")
    private BigDecimal price;

    @NotNull(message = "Thể loại không được để trống")
    private Long categoryId;

    @NotNull(message = "Tác giả không được để trống")
    private Long authorId;

    @NotNull(message = "Nhà xuất bản không được để trống")
    private Long publisherId;

    @NotNull(message = "Trạng thái không được để trống")
    private BookStatus status;

}
