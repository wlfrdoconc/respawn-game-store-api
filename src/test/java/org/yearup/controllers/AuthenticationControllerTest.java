package org.yearup.controllers;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.yearup.models.User;
import org.yearup.models.authentication.RegisterUserDto;
import org.yearup.security.jwt.TokenProvider;
import org.yearup.service.ProfileService;
import org.yearup.service.UserService;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AuthenticationControllerTest {

    private final UserService userService = mock(UserService.class);
    private final ProfileService profileService = mock(ProfileService.class);

    private final AuthenticationController controller =
            new AuthenticationController(
                    mock(TokenProvider.class),
                    mock(AuthenticationManager.class),
                    userService,
                    profileService
            );

    // Every new account is an ordinary user, whatever role was sent
    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"USER", "ADMIN", "ROLE_ADMIN", "USER,ADMIN"})
    void register_shouldAlwaysCreateOrdinaryUser(String role) {

        when(userService.create(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        RegisterUserDto request = new RegisterUserDto();
        request.setUsername("newuser");
        request.setPassword("test-password");
        request.setConfirmPassword("test-password");
        request.setRole(role);

        ResponseEntity<User> response = controller.register(request);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());

        User created = response.getBody();

        assertNotNull(created);
        assertEquals("ROLE_USER", created.getRole());
        assertEquals(1, created.getAuthorities().size());
    }

    // The role is no longer required
    @Test
    void register_shouldAcceptRequestWithoutRole() throws Exception {

        when(userService.create(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).build();

        mvc.perform(post("/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "newuser",
                                  "password": "test-password",
                                  "confirmPassword": "test-password"
                                }
                                """))
                .andExpect(status().isCreated());
    }
}
