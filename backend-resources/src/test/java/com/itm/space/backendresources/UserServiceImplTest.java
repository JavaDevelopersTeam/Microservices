package com.itm.space.backendresources;

import com.itm.space.backendresources.api.request.UserRequest;
import com.itm.space.backendresources.api.response.UserResponse;
import com.itm.space.backendresources.exception.BackendResourcesException;
import com.itm.space.backendresources.service.UserService;
import org.junit.jupiter.api.Test;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.resource.*;
import org.keycloak.representations.idm.MappingsRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpStatus;

import javax.ws.rs.core.Response;
import java.net.URI;
import java.util.Collections;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class UserServiceImplTest extends BaseIntegrationTest {

    @Autowired
    private UserService userService;

    @MockBean
    private Keycloak keycloakClient;

    @MockBean
    private RealmResource realmResource;

    @MockBean
    private UsersResource usersResource;

    @MockBean
    private UserResource userResource;

    @Test
    void createUser_ShouldSuccess() {

        UserRequest request = new UserRequest(
                "test_user",
                    "test@email.com",
                "test_password",
                "Alex",
                "Alexandrovich");

        when(keycloakClient.realm(any())).thenReturn(realmResource);
        when(realmResource.users()).thenReturn(usersResource);


        Response response = Response.created(URI.create("http://localhost/123")).build();
        when(usersResource.create(any(UserRepresentation.class))).thenReturn(response);


        userService.createUser(request);


        verify(usersResource).create(any(UserRepresentation.class));
    }

    @Test
    void getUserById_ShouldReturnUserResponse() {
        //
        UUID userId = UUID.randomUUID();
        UserRepresentation userRep = new UserRepresentation();
        userRep.setId(userId.toString());
        userRep.setEmail("test@email.com");

        when(keycloakClient.realm(any())).thenReturn(realmResource);
        when(realmResource.users()).thenReturn(usersResource);
        when(usersResource.get(String.valueOf(userId))).thenReturn(userResource);


        when(userResource.toRepresentation()).thenReturn(userRep);


        RoleMappingResource roleMappingResource = mock(RoleMappingResource.class);
        RolesResource rolesResource = mock(RolesResource.class);
        when(userResource.roles()).thenReturn(roleMappingResource);
        when(roleMappingResource.getAll()).thenReturn((MappingsRepresentation) rolesResource);
        when(((MappingsRepresentation) rolesResource).getRealmMappings()).thenReturn(Collections.emptyList());


        when(userResource.groups()).thenReturn(Collections.emptyList());

        UserResponse result = userService.getUserById(userId);

        assertThat(result).isNotNull();
        assertThat(result.getEmail()).isEqualTo("test@email.com");
        verify(userResource).toRepresentation();
    }

    @Test
    void getUserById_ShouldThrowException_WhenKeycloakFails() {

        UUID userId = UUID.randomUUID();
        when(keycloakClient.realm(any())).thenReturn(realmResource);
        when(realmResource.users()).thenReturn(usersResource);
        when(usersResource.get(any())).thenThrow(new RuntimeException("Keycloak connection error"));


        BackendResourcesException exception = assertThrows(BackendResourcesException.class,
                () -> userService.getUserById(userId));

        assertThat(exception.getHttpStatus()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
