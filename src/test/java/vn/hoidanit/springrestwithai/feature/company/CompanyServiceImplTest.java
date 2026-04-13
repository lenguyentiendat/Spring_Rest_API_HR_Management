package vn.hoidanit.springrestwithai.feature.company;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import vn.hoidanit.springrestwithai.exception.DuplicateResourceException;
import vn.hoidanit.springrestwithai.exception.ResourceNotFoundException;
import vn.hoidanit.springrestwithai.feature.company.dto.CompanyResponse;
import vn.hoidanit.springrestwithai.feature.company.dto.CreateCompanyRequest;
import vn.hoidanit.springrestwithai.feature.company.dto.UpdateCompanyRequest;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CompanyServiceImplTest {

    @Mock
    private CompanyRepository companyRepository;

    @InjectMocks
    private CompanyServiceImpl companyService;

    @Test
    @DisplayName("Should create company successfully when name is unique")
    void createCompany_uniqueName_success() {
        CreateCompanyRequest request = new CreateCompanyRequest(
                "HoiDanIT", "Education", "HCM", "/logos/hoidanit.png");
        Company company = buildCompany(1L, "HoiDanIT", "Education", "HCM", "/logos/hoidanit.png");

        when(companyRepository.existsByNameIgnoreCase("HoiDanIT")).thenReturn(false);
        when(companyRepository.save(org.mockito.ArgumentMatchers.any(Company.class))).thenReturn(company);

        CompanyResponse result = companyService.createCompany(request);

        assertEquals("HoiDanIT", result.name());
        verify(companyRepository).save(org.mockito.ArgumentMatchers.any(Company.class));
    }

    @Test
    @DisplayName("Should throw DuplicateResourceException when creating duplicate company name")
    void createCompany_duplicateName_throwsDuplicateResourceException() {
        CreateCompanyRequest request = new CreateCompanyRequest(
                "HoiDanIT", "Education", "HCM", "/logos/hoidanit.png");

        when(companyRepository.existsByNameIgnoreCase("HoiDanIT")).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> companyService.createCompany(request));
    }

    @Test
    @DisplayName("Should return company response when id exists")
    void getCompanyById_existingId_returnsCompanyResponse() {
        Company company = buildCompany(1L, "HoiDanIT", "Education", "HCM", "/logos/hoidanit.png");
        when(companyRepository.findById(1L)).thenReturn(Optional.of(company));

        CompanyResponse result = companyService.getCompanyById(1L);

        assertEquals(1L, result.id());
        assertEquals("HoiDanIT", result.name());
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when id does not exist")
    void getCompanyById_missingId_throwsResourceNotFoundException() {
        when(companyRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> companyService.getCompanyById(99L));
    }

    @Test
    @DisplayName("Should return paged companies when companies exist")
    void getAllCompanies_companiesExist_returnsPage() {
        Company company = buildCompany(1L, "HoiDanIT", "Education", "HCM", "/logos/hoidanit.png");
        PageRequest pageRequest = PageRequest.of(0, 10);
        Page<Company> page = new PageImpl<>(List.of(company), pageRequest, 1);
        when(companyRepository.findAll(pageRequest)).thenReturn(page);

        Page<CompanyResponse> result = companyService.getAllCompanies(pageRequest);

        assertEquals(1, result.getTotalElements());
        assertEquals("HoiDanIT", result.getContent().getFirst().name());
    }

    @Test
    @DisplayName("Should return empty page when no company exists")
    void getAllCompanies_noCompany_returnsEmptyPage() {
        PageRequest pageRequest = PageRequest.of(0, 10);
        when(companyRepository.findAll(pageRequest)).thenReturn(Page.empty(pageRequest));

        Page<CompanyResponse> result = companyService.getAllCompanies(pageRequest);

        assertEquals(0, result.getTotalElements());
    }

    @Test
    @DisplayName("Should update company successfully when id exists and name is unique")
    void updateCompany_existingIdAndUniqueName_success() {
        UpdateCompanyRequest request = new UpdateCompanyRequest(
                1L, "FPT Software", "IT outsourcing", "Ha Noi", "/logos/fpt.png");
        Company existing = buildCompany(1L, "HoiDanIT", "Education", "HCM", "/logos/hoidanit.png");
        Company updated = buildCompany(1L, "FPT Software", "IT outsourcing", "Ha Noi", "/logos/fpt.png");

        when(companyRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(companyRepository.existsByNameIgnoreCaseAndIdNot("FPT Software", 1L)).thenReturn(false);
        when(companyRepository.save(existing)).thenReturn(updated);

        CompanyResponse result = companyService.updateCompany(request);

        assertEquals("FPT Software", result.name());
        assertEquals("Ha Noi", result.address());
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when updating non-existing company")
    void updateCompany_missingId_throwsResourceNotFoundException() {
        UpdateCompanyRequest request = new UpdateCompanyRequest(
                2L, "FPT Software", "IT outsourcing", "Ha Noi", "/logos/fpt.png");
        when(companyRepository.findById(2L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> companyService.updateCompany(request));
    }

    @Test
    @DisplayName("Should throw DuplicateResourceException when updating to duplicate company name")
    void updateCompany_duplicateName_throwsDuplicateResourceException() {
        UpdateCompanyRequest request = new UpdateCompanyRequest(
                1L, "FPT Software", "IT outsourcing", "Ha Noi", "/logos/fpt.png");
        Company existing = buildCompany(1L, "HoiDanIT", "Education", "HCM", "/logos/hoidanit.png");

        when(companyRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(companyRepository.existsByNameIgnoreCaseAndIdNot("FPT Software", 1L)).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> companyService.updateCompany(request));
    }

    @Test
    @DisplayName("Should delete company successfully when id exists")
    void deleteCompany_existingId_success() {
        when(companyRepository.existsById(1L)).thenReturn(true);
        doNothing().when(companyRepository).deleteById(1L);

        companyService.deleteCompany(1L);

        verify(companyRepository).deleteById(1L);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when deleting non-existing company")
    void deleteCompany_missingId_throwsResourceNotFoundException() {
        when(companyRepository.existsById(100L)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> companyService.deleteCompany(100L));
    }

    private Company buildCompany(Long id, String name, String description, String address, String logo) {
        Company company = new Company();
        company.setId(id);
        company.setName(name);
        company.setDescription(description);
        company.setAddress(address);
        company.setLogo(logo);
        return company;
    }
}
