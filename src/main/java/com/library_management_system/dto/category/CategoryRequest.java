package com.library_management_system.dto.category;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CategoryRequest {

    @NotBlank(message = "Tên thể loại không được để trống")
    @Size(max = 150, message = "Tên thể loại không vượt quá 150 ký tự")
    private String categoryName;

    @Size(max = 500, message = "Mô tả không vượt quá 500 ký tự")
    private String description;

}
