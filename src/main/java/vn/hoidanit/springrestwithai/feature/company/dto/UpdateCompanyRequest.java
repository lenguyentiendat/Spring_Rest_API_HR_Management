package vn.hoidanit.springrestwithai.feature.company.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record UpdateCompanyRequest(
        @NotNull(message = "Id không được để trống")
        @Positive(message = "Id phải lớn hơn 0")
        Long id,

        @NotBlank(message = "Tên công ty không được để trống")
        @Size(max = 255, message = "Tên công ty không được quá 255 ký tự")
        String name,

        @Size(max = 2000, message = "Mô tả không được quá 2000 ký tự")
        String description,

        @Size(max = 255, message = "Địa chỉ không được quá 255 ký tự")
        String address,

        @Size(max = 255, message = "Logo không được quá 255 ký tự")
        String logo
) {
}
