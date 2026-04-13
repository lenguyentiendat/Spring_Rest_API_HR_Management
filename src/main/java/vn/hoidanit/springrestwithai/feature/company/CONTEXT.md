# Company Feature Context

## Scope
- Implement CRUD cho `Company` tại endpoint `/api/v1/companies`.
- Dùng `name` làm ràng buộc chống trùng ở cả service và database.

## Design
- `Company` entity map với bảng `companies`.
- Cột `name` khai báo `@Column(unique = true)` để tạo unique constraint ở schema.
- `CompanyService` tách interface và implementation.
- Controller dùng `ApiResponse<T>` nhất quán với phần còn lại của project.
- GET list hỗ trợ `page`, `size`, `sort` và trả về `Page<CompanyResponse>`.

## Validation & Errors
- Request DTO dùng Jakarta Validation (`@NotBlank`, `@Size`, `@Positive`).
- Trùng `name` được chặn sớm tại service (`existsByNameIgnoreCase`) và ném `DuplicateResourceException` → HTTP 409.
- Database vẫn đảm bảo toàn vẹn dữ liệu nhờ unique constraint trên `companies.name`.
- Không tìm thấy bản ghi ném `ResourceNotFoundException` → HTTP 404.

## Test Coverage
- `CompanyServiceImplTest`: full unit test cho create/get/list/update/delete.
- `CompanyControllerTest`: integration flow cho auth, success, validation, conflict, not-found.
