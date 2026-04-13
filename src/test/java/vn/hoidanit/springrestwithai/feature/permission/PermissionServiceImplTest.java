package vn.hoidanit.springrestwithai.feature.permission;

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
import vn.hoidanit.springrestwithai.feature.permission.dto.CreatePermissionRequest;
import vn.hoidanit.springrestwithai.feature.permission.dto.PermissionResponse;
import vn.hoidanit.springrestwithai.feature.permission.dto.UpdatePermissionRequest;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PermissionServiceImplTest {

    @Mock
    private PermissionRepository permissionRepository;

    @InjectMocks
    private PermissionServiceImpl permissionService;

    @Test
    @DisplayName("Should create permission successfully when apiPath and method are unique")
    void createPermission_uniqueApiPathAndMethod_success() {
        CreatePermissionRequest request = new CreatePermissionRequest(
                "CREATE_USER", "/api/v1/users", "POST", "USER");
        Permission permission = buildPermission(1L, "CREATE_USER", "/api/v1/users", "POST", "USER");

        when(permissionRepository.existsByApiPathAndMethod("/api/v1/users", "POST")).thenReturn(false);
        when(permissionRepository.save(org.mockito.ArgumentMatchers.any(Permission.class))).thenReturn(permission);

        PermissionResponse result = permissionService.createPermission(request);

        assertEquals("CREATE_USER", result.name());
        verify(permissionRepository).save(org.mockito.ArgumentMatchers.any(Permission.class));
    }

    @Test
    @DisplayName("Should throw DuplicateResourceException when creating duplicate apiPath and method")
    void createPermission_duplicateApiPathAndMethod_throwsDuplicateResourceException() {
        CreatePermissionRequest request = new CreatePermissionRequest(
                "CREATE_USER", "/api/v1/users", "POST", "USER");

        when(permissionRepository.existsByApiPathAndMethod("/api/v1/users", "POST")).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> permissionService.createPermission(request));
    }

    @Test
    @DisplayName("Should return permission response when id exists")
    void getPermissionById_existingId_returnsPermissionResponse() {
        Permission permission = buildPermission(1L, "VIEW_USERS", "/api/v1/users", "GET", "USER");
        when(permissionRepository.findById(1L)).thenReturn(Optional.of(permission));

        PermissionResponse result = permissionService.getPermissionById(1L);

        assertEquals(1L, result.id());
        assertEquals("VIEW_USERS", result.name());
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when id does not exist")
    void getPermissionById_missingId_throwsResourceNotFoundException() {
        when(permissionRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> permissionService.getPermissionById(99L));
    }

    @Test
    @DisplayName("Should return paged permissions when permissions exist")
    void getAllPermissions_permissionsExist_returnsPage() {
        Permission permission = buildPermission(1L, "VIEW_USERS", "/api/v1/users", "GET", "USER");
        PageRequest pageRequest = PageRequest.of(0, 10);
        Page<Permission> page = new PageImpl<>(List.of(permission), pageRequest, 1);
        when(permissionRepository.findAll(pageRequest)).thenReturn(page);

        Page<PermissionResponse> result = permissionService.getAllPermissions(pageRequest);

        assertEquals(1, result.getTotalElements());
        assertEquals("VIEW_USERS", result.getContent().getFirst().name());
    }

    @Test
    @DisplayName("Should return empty page when no permission exists")
    void getAllPermissions_noPermission_returnsEmptyPage() {
        PageRequest pageRequest = PageRequest.of(0, 10);
        when(permissionRepository.findAll(pageRequest)).thenReturn(Page.empty(pageRequest));

        Page<PermissionResponse> result = permissionService.getAllPermissions(pageRequest);

        assertEquals(0, result.getTotalElements());
    }

    @Test
    @DisplayName("Should update permission successfully when id exists and apiPath method is unique")
    void updatePermission_existingIdAndUniqueApiPathMethod_success() {
        UpdatePermissionRequest request = new UpdatePermissionRequest(
                1L, "UPDATE_USER", "/api/v1/users", "PUT", "USER");
        Permission existing = buildPermission(1L, "OLD", "/old", "GET", "USER");
        Permission updated = buildPermission(1L, "UPDATE_USER", "/api/v1/users", "PUT", "USER");

        when(permissionRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(permissionRepository.existsByApiPathAndMethodAndIdNot("/api/v1/users", "PUT", 1L)).thenReturn(false);
        when(permissionRepository.save(existing)).thenReturn(updated);

        PermissionResponse result = permissionService.updatePermission(request);

        assertEquals("UPDATE_USER", result.name());
        assertEquals("PUT", result.method());
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when updating non-existing permission")
    void updatePermission_missingId_throwsResourceNotFoundException() {
        UpdatePermissionRequest request = new UpdatePermissionRequest(
                2L, "UPDATE_USER", "/api/v1/users", "PUT", "USER");
        when(permissionRepository.findById(2L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> permissionService.updatePermission(request));
    }

    @Test
    @DisplayName("Should throw DuplicateResourceException when updating to duplicate apiPath and method")
    void updatePermission_duplicateApiPathAndMethod_throwsDuplicateResourceException() {
        UpdatePermissionRequest request = new UpdatePermissionRequest(
                1L, "UPDATE_USER", "/api/v1/users", "PUT", "USER");
        Permission existing = buildPermission(1L, "OLD", "/old", "GET", "USER");

        when(permissionRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(permissionRepository.existsByApiPathAndMethodAndIdNot("/api/v1/users", "PUT", 1L)).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> permissionService.updatePermission(request));
    }

    @Test
    @DisplayName("Should delete permission successfully when id exists")
    void deletePermission_existingId_success() {
        when(permissionRepository.existsById(1L)).thenReturn(true);
        doNothing().when(permissionRepository).deleteById(1L);

        permissionService.deletePermission(1L);

        verify(permissionRepository).deleteById(1L);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when deleting non-existing permission")
    void deletePermission_missingId_throwsResourceNotFoundException() {
        when(permissionRepository.existsById(100L)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> permissionService.deletePermission(100L));
    }

    private Permission buildPermission(Long id, String name, String apiPath, String method, String module) {
        Permission permission = new Permission();
        permission.setId(id);
        permission.setName(name);
        permission.setApiPath(apiPath);
        permission.setMethod(method);
        permission.setModule(module);
        return permission;
    }
}
