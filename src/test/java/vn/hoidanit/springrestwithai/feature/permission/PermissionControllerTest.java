package vn.hoidanit.springrestwithai.feature.permission;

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
class PermissionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PermissionRepository permissionRepository;

    @BeforeEach
    void setUp() {
        permissionRepository.deleteAll();
    }

    @Test
    @DisplayName("Should create permission and return 201 when request is valid and authorized")
    void createPermission_validRequestAndAuthorized_returnsCreated() throws Exception {
        String requestBody = """
                {
                  "name": "CREATE_USER",
                  "apiPath": "/api/v1/users",
                  "method": "POST",
                  "module": "USER"
                }
                """;

        mockMvc.perform(post("/api/v1/permissions")
                        .with(jwt())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.statusCode").value(201))
                .andExpect(jsonPath("$.data.id").isNumber())
                .andExpect(jsonPath("$.data.name").value("CREATE_USER"));
    }

    @Test
    @DisplayName("Should return 400 when creating permission with invalid method")
    void createPermission_invalidMethod_returnsBadRequest() throws Exception {
        String requestBody = """
                {
                  "name": "CREATE_USER",
                  "apiPath": "/api/v1/users",
                  "method": "INVALID",
                  "module": "USER"
                }
                """;

        mockMvc.perform(post("/api/v1/permissions")
                        .with(jwt())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.statusCode").value(400));
    }

    @Test
    @DisplayName("Should return 409 when creating permission with duplicate apiPath and method")
    void createPermission_duplicateApiPathAndMethod_returnsConflict() throws Exception {
        Permission permission = new Permission();
        permission.setName("VIEW_USERS");
        permission.setApiPath("/api/v1/users");
        permission.setMethod("GET");
        permission.setModule("USER");
        permissionRepository.save(permission);

        String requestBody = """
                {
                  "name": "VIEW_USERS_2",
                  "apiPath": "/api/v1/users",
                  "method": "GET",
                  "module": "USER"
                }
                """;

        mockMvc.perform(post("/api/v1/permissions")
                        .with(jwt())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.statusCode").value(409));
    }

    @Test
    @DisplayName("Should return 401 when creating permission without JWT")
    void createPermission_withoutJwt_returnsUnauthorized() throws Exception {
        String requestBody = """
                {
                  "name": "CREATE_USER",
                  "apiPath": "/api/v1/users",
                  "method": "POST",
                  "module": "USER"
                }
                """;

        mockMvc.perform(post("/api/v1/permissions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Should return 200 and permission data when id exists and authorized")
    void getPermissionById_existingIdAndAuthorized_returnsOk() throws Exception {
        Permission saved = new Permission();
        saved.setName("VIEW_USERS");
        saved.setApiPath("/api/v1/users");
        saved.setMethod("GET");
        saved.setModule("USER");
        saved = permissionRepository.save(saved);

        mockMvc.perform(get("/api/v1/permissions/{id}", saved.getId()).with(jwt()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusCode").value(200))
                .andExpect(jsonPath("$.data.id").value(saved.getId()));
    }

    @Test
    @DisplayName("Should return 404 when getting permission by non-existing id")
    void getPermissionById_missingId_returnsNotFound() throws Exception {
        mockMvc.perform(get("/api/v1/permissions/{id}", 9999L).with(jwt()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.statusCode").value(404));
    }

    @Test
    @DisplayName("Should return 401 when getting permission by id without JWT")
    void getPermissionById_withoutJwt_returnsUnauthorized() throws Exception {
        mockMvc.perform(get("/api/v1/permissions/{id}", 1L))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Should return paginated permissions when authorized")
    void getAllPermissions_authorized_returnsOk() throws Exception {
        Permission permission = new Permission();
        permission.setName("VIEW_USERS");
        permission.setApiPath("/api/v1/users");
        permission.setMethod("GET");
        permission.setModule("USER");
        permissionRepository.save(permission);

        mockMvc.perform(get("/api/v1/permissions?page=1&size=10&sort=id,asc").with(jwt()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusCode").value(200))
                .andExpect(jsonPath("$.data.content").isArray());
    }

    @Test
    @DisplayName("Should update permission and return 200 when request is valid")
    void updatePermission_validRequest_returnsOk() throws Exception {
        Permission permission = new Permission();
        permission.setName("VIEW_USERS");
        permission.setApiPath("/api/v1/users");
        permission.setMethod("GET");
        permission.setModule("USER");
        permission = permissionRepository.save(permission);

        String requestBody = """
                {
                  "id": %d,
                  "name": "UPDATE_USER",
                  "apiPath": "/api/v1/users",
                  "method": "PUT",
                  "module": "USER"
                }
                """.formatted(permission.getId());

        mockMvc.perform(put("/api/v1/permissions")
                        .with(jwt())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusCode").value(200))
                .andExpect(jsonPath("$.data.name").value("UPDATE_USER"))
                .andExpect(jsonPath("$.data.method").value("PUT"));
    }

    @Test
    @DisplayName("Should return 400 when updating permission with invalid request")
    void updatePermission_invalidRequest_returnsBadRequest() throws Exception {
        String requestBody = """
                {
                  "id": 1,
                  "name": "",
                  "apiPath": "/api/v1/users",
                  "method": "PUT",
                  "module": "USER"
                }
                """;

        mockMvc.perform(put("/api/v1/permissions")
                        .with(jwt())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.statusCode").value(400));
    }

    @Test
    @DisplayName("Should return 404 when updating non-existing permission")
    void updatePermission_missingId_returnsNotFound() throws Exception {
        String requestBody = """
                {
                  "id": 999,
                  "name": "UPDATE_USER",
                  "apiPath": "/api/v1/users",
                  "method": "PUT",
                  "module": "USER"
                }
                """;

        mockMvc.perform(put("/api/v1/permissions")
                        .with(jwt())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.statusCode").value(404));
    }

    @Test
    @DisplayName("Should delete permission and return 200 when id exists")
    void deletePermission_existingId_returnsOk() throws Exception {
        Permission permission = new Permission();
        permission.setName("DELETE_USER");
        permission.setApiPath("/api/v1/users/{id}");
        permission.setMethod("DELETE");
        permission.setModule("USER");
        permission = permissionRepository.save(permission);

        mockMvc.perform(delete("/api/v1/permissions/{id}", permission.getId()).with(jwt()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusCode").value(200));
    }

    @Test
    @DisplayName("Should return 404 when deleting non-existing permission")
    void deletePermission_missingId_returnsNotFound() throws Exception {
        mockMvc.perform(delete("/api/v1/permissions/{id}", 12345L).with(jwt()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.statusCode").value(404));
    }
}
