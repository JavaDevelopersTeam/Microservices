package com.itm.space.backendresources;


import com.itm.space.backendresources.api.request.UserRequest;
import com.itm.space.backendresources.api.response.UserResponse;
import com.itm.space.backendresources.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.test.context.support.WithMockUser;

import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class UserControllerTest extends BaseIntegrationTest {

    @MockBean
    private UserService userService;

    @Test
    @WithMockUser(roles = "MODERATOR")
    void create_ShouldReturnOk_WhenUserIsModerator() throws Exception {
        UserRequest userRequest = new UserRequest(
                "test_user",
                    "test@example.com",
                "test_password",
                "Stas",
                "Ryabtsev"
        );

        doNothing().when(userService).createUser(any(UserRequest.class));

        mvc.perform(requestWithContent(post("/api/users"), userRequest)).andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "MODERATOR")
    void getUserById_ShouldReturnUserResponse_WhenUserIsModerator() throws Exception {
        UUID userId = UUID.randomUUID();
        UserResponse userResponse = new UserResponse(
                "First",
                "Last",
                "test@example.com",
                List.of("ROLE_USER"),
                List.of("Group1")
        );
        //
        when(userService.getUserById(userId)).thenReturn(userResponse);

        mvc.perform(requestToJson(get("/api/users/{id}", userId)))
                        .andExpect(status()
                        .isOk())
                        .andExpect(jsonPath("$.firstName")
                        .value("First"))
                        .andExpect(jsonPath("$.lastName")
                        .value("Last"))
                        .andExpect(jsonPath("$.email")
                        .value("test@example.com")
                        );
    }

    @Test
    @WithMockUser(username = "moderator_user", roles = "MODERATOR")
    void hello_ShouldReturnUsername_WhenUserIsModerator() throws Exception {
        mvc.perform(requestToJson(get("/api/users/hello")))
                        .andExpect(status()
                        .isOk())
                        .andExpect(content()
                        .string("moderator_user")
                        );
    }

    @Test
    @WithMockUser(roles = "USER")
    void anyMethod_ShouldReturnForbidden_WhenUserHasWrongRole() throws Exception {
        mvc.perform(requestToJson(get("/api/users/hello"))).andExpect(status().isForbidden());
    }

    @Test
    void anyMethod_ShouldReturnUnauthorized_WhenUserNotAuthenticated() throws Exception {
        mvc.perform(requestToJson(get("/api/users/hello"))).andExpect(status().isUnauthorized());
    }
}
