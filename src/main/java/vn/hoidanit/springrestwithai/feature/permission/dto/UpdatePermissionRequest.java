package vn.hoidanit.springrestwithai.feature.permission.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record UpdatePermissionRequest(
        @NotNull(message = "Id không được để trống")
        @Positive(message = "Id phải lớn hơn 0")
        Long id,

        @NotBlank(message = "Tên quyền không được để trống")
        @Size(max = 100, message = "Tên quyền không được quá 100 ký tự")
        String name,

        @NotBlank(message = "API path không được để trống")
        @Size(max = 255, message = "API path không được quá 255 ký tự")
        String apiPath,

        @NotBlank(message = "Method không được để trống")
        @Pattern(regexp = "GET|POST|PUT|DELETE|PATCH", message = "Method phải là GET, POST, PUT, DELETE hoặc PATCH")
        String method,

        @NotBlank(message = "Module không được để trống")
        @Size(max = 100, message = "Module không được quá 100 ký tự")
        String module
) {
}
