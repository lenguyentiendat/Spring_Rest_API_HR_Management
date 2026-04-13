package vn.hoidanit.springrestwithai.feature.company.dto;

import vn.hoidanit.springrestwithai.feature.company.Company;

import java.time.OffsetDateTime;
import java.time.ZoneId;

public record CompanyResponse(
        Long id,
        String name,
        String description,
        String address,
        String logo,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
    private static final ZoneId APP_ZONE = ZoneId.of("Asia/Bangkok");

    public static CompanyResponse fromEntity(Company company) {
        return new CompanyResponse(
                company.getId(),
                company.getName(),
                company.getDescription(),
                company.getAddress(),
                company.getLogo(),
                company.getCreatedAt() == null ? null : company.getCreatedAt().atZone(APP_ZONE).toOffsetDateTime(),
                company.getUpdatedAt() == null ? null : company.getUpdatedAt().atZone(APP_ZONE).toOffsetDateTime()
        );
    }
}
