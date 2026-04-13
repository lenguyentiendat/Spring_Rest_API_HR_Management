package vn.hoidanit.springrestwithai.feature.company;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class CompanyControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CompanyRepository companyRepository;

    @BeforeEach
    void setUp() {
        companyRepository.deleteAll();
    }

    @Test
    @DisplayName("Should create company and return 201 when request is valid and authorized")
    void createCompany_validRequestAndAuthorized_returnsCreated() throws Exception {
        String requestBody = """
                {
                  "name": "FPT Software",
                  "description": "IT outsourcing",
                  "address": "Ha Noi",
                  "logo": "/logos/fpt.png"
                }
                """;

        mockMvc.perform(post("/api/v1/companies")
                        .with(jwt())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.statusCode").value(201))
                .andExpect(jsonPath("$.data.id").isNumber())
                .andExpect(jsonPath("$.data.name").value("FPT Software"));
    }

    @Test
    @DisplayName("Should return 400 when creating company with blank name")
    void createCompany_blankName_returnsBadRequest() throws Exception {
        String requestBody = """
                {
                  "name": "",
                  "description": "IT outsourcing",
                  "address": "Ha Noi",
                  "logo": "/logos/fpt.png"
                }
                """;

        mockMvc.perform(post("/api/v1/companies")
                        .with(jwt())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.statusCode").value(400));
    }

    @Test
    @DisplayName("Should return 409 when creating company with duplicate name")
    void createCompany_duplicateName_returnsConflict() throws Exception {
        Company company = new Company();
        company.setName("FPT Software");
        company.setDescription("IT outsourcing");
        company.setAddress("Ha Noi");
        company.setLogo("/logos/fpt.png");
        companyRepository.save(company);

        String requestBody = """
                {
                  "name": "fpt software",
                  "description": "Technology services",
                  "address": "Da Nang",
                  "logo": "/logos/fpt-new.png"
                }
                """;

        mockMvc.perform(post("/api/v1/companies")
                        .with(jwt())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.statusCode").value(409));
    }

    @Test
    @DisplayName("Should return 401 when creating company without JWT")
    void createCompany_withoutJwt_returnsUnauthorized() throws Exception {
        String requestBody = """
                {
                  "name": "FPT Software",
                  "description": "IT outsourcing",
                  "address": "Ha Noi",
                  "logo": "/logos/fpt.png"
                }
                """;

        mockMvc.perform(post("/api/v1/companies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Should return 200 and company data when id exists and authorized")
    void getCompanyById_existingIdAndAuthorized_returnsOk() throws Exception {
        Company saved = new Company();
        saved.setName("FPT Software");
        saved.setDescription("IT outsourcing");
        saved.setAddress("Ha Noi");
        saved.setLogo("/logos/fpt.png");
        saved = companyRepository.save(saved);

        mockMvc.perform(get("/api/v1/companies/{id}", saved.getId()).with(jwt()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusCode").value(200))
                .andExpect(jsonPath("$.data.id").value(saved.getId()));
    }

    @Test
    @DisplayName("Should return 404 when getting company by non-existing id")
    void getCompanyById_missingId_returnsNotFound() throws Exception {
        mockMvc.perform(get("/api/v1/companies/{id}", 9999L).with(jwt()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.statusCode").value(404));
    }

    @Test
    @DisplayName("Should return 401 when getting company by id without JWT")
    void getCompanyById_withoutJwt_returnsUnauthorized() throws Exception {
        mockMvc.perform(get("/api/v1/companies/{id}", 1L))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Should return paginated companies when authorized")
    void getAllCompanies_authorized_returnsOk() throws Exception {
        Company company = new Company();
        company.setName("FPT Software");
        company.setDescription("IT outsourcing");
        company.setAddress("Ha Noi");
        company.setLogo("/logos/fpt.png");
        companyRepository.save(company);

        mockMvc.perform(get("/api/v1/companies?page=1&size=10&sort=id,asc").with(jwt()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusCode").value(200))
                .andExpect(jsonPath("$.data.content").isArray());
    }

    @Test
    @DisplayName("Should update company and return 200 when request is valid")
    void updateCompany_validRequest_returnsOk() throws Exception {
        Company company = new Company();
        company.setName("FPT Software");
        company.setDescription("IT outsourcing");
        company.setAddress("Ha Noi");
        company.setLogo("/logos/fpt.png");
        company = companyRepository.save(company);

        String requestBody = """
                {
                  "id": %d,
                  "name": "FPT Software Updated",
                  "description": "Technology services",
                  "address": "Da Nang",
                  "logo": "/logos/fpt-new.png"
                }
                """.formatted(company.getId());

        mockMvc.perform(put("/api/v1/companies")
                        .with(jwt())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusCode").value(200))
                .andExpect(jsonPath("$.data.name").value("FPT Software Updated"))
                .andExpect(jsonPath("$.data.address").value("Da Nang"));
    }

    @Test
    @DisplayName("Should return 400 when updating company with invalid request")
    void updateCompany_invalidRequest_returnsBadRequest() throws Exception {
        String requestBody = """
                {
                  "id": 1,
                  "name": "",
                  "description": "Technology services",
                  "address": "Da Nang",
                  "logo": "/logos/fpt-new.png"
                }
                """;

        mockMvc.perform(put("/api/v1/companies")
                        .with(jwt())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.statusCode").value(400));
    }

    @Test
    @DisplayName("Should return 404 when updating non-existing company")
    void updateCompany_missingId_returnsNotFound() throws Exception {
        String requestBody = """
                {
                  "id": 999,
                  "name": "FPT Software Updated",
                  "description": "Technology services",
                  "address": "Da Nang",
                  "logo": "/logos/fpt-new.png"
                }
                """;

        mockMvc.perform(put("/api/v1/companies")
                        .with(jwt())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.statusCode").value(404));
    }

    @Test
    @DisplayName("Should delete company and return 200 when id exists")
    void deleteCompany_existingId_returnsOk() throws Exception {
        Company company = new Company();
        company.setName("FPT Software");
        company.setDescription("IT outsourcing");
        company.setAddress("Ha Noi");
        company.setLogo("/logos/fpt.png");
        company = companyRepository.save(company);

        mockMvc.perform(delete("/api/v1/companies/{id}", company.getId()).with(jwt()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusCode").value(200));
    }

    @Test
    @DisplayName("Should return 404 when deleting non-existing company")
    void deleteCompany_missingId_returnsNotFound() throws Exception {
        mockMvc.perform(delete("/api/v1/companies/{id}", 12345L).with(jwt()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.statusCode").value(404));
    }
}
