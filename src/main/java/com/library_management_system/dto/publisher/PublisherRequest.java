package com.library_management_system.dto.publisher;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PublisherRequest {

    @NotBlank(message = "Tên nhà xuất bản không được để trống")
    @Size(max = 150, message = "Tên nhà xuất bản không vượt quá 150 ký tự")
    private String publisherName;

    @Size(max = 255, message = "Địa chỉ không vượt quá 255 ký tự")
    private String address;

    @Email(message = "Email không hợp lệ")
    @Size(max = 100, message = "Email không vượt quá 100 ký tự")
    private String email;

    @Pattern(regexp = "^(0[3|5|7|8|9])([0-9]{8})$|^$", message = "Số điện thoại không hợp lệ")
    private String phone;

    @Size(max = 255, message = "Website không vượt quá 255 ký tự")
    private String website;

}
