package vn.hoidanit.springrestwithai.feature.permission.dto;

import vn.hoidanit.springrestwithai.feature.permission.Permission;

import java.time.LocalDateTime;

public record PermissionResponse(
        Long id,
        String name,
        String apiPath,
        String method,
        String module,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static PermissionResponse fromEntity(Permission permission) {
        return new PermissionResponse(
                permission.getId(),
                permission.getName(),
                permission.getApiPath(),
                permission.getMethod(),
                permission.getModule(),
                permission.getCreatedAt(),
                permission.getUpdatedAt()
        );
    }
}
