# Permission Feature Context

## Scope
- Implement CRUD cho `Permission` tại endpoint `/api/v1/permissions`.
- Dùng `apiPath + method` làm ràng buộc nghiệp vụ chống trùng.

## Design
- `Permission` entity map với bảng `permissions`.
- `PermissionService` tách interface và implementation.
- Controller dùng `ApiResponse<T>` nhất quán với phần còn lại của project.
- GET list hỗ trợ `page`, `size`, `sort` và trả về `Page<PermissionResponse>`.

## Validation & Errors
- Request DTO dùng Jakarta Validation (`@NotBlank`, `@Size`, `@Pattern`, `@Positive`).
- Trùng `apiPath + method` ném `DuplicateResourceException` → HTTP 409.
- Không tìm thấy bản ghi ném `ResourceNotFoundException` → HTTP 404.

## Test Coverage
- `PermissionServiceImplTest`: full unit test cho create/get/list/update/delete.
- `PermissionControllerTest`: integration flow cho auth, success, validation, conflict, not-found.
