package com.library_management_system.dto.author;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class AuthorRequest {

    @NotBlank(message = "Tên tác giả không được để trống")
    @Size(max = 150, message = "Tên tác giả không vượt quá 150 ký tự")
    private String authorName;

    @Past(message = "Ngày sinh phải là ngày trong quá khứ")
    private LocalDate birthday;

    @Size(max = 100, message = "Quốc tịch không vượt quá 100 ký tự")
    private String nationality;

    @Size(max = 2000, message = "Tiểu sử không vượt quá 2000 ký tự")
    private String biography;

}
