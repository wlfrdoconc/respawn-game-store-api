package org.yearup.controllers;

import org.junit.jupiter.api.Test;
import org.yearup.models.Profile;
import org.yearup.models.User;
import org.yearup.service.ProfileService;
import org.yearup.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ProfileControllerTest
{
    // Issue #16: Retrieve the authenticated user's profile
    @Test
    void getProfile_shouldReturnCurrentUsersProfile()
    {
        // Arrange
        ProfileService profileService = mock(ProfileService.class);
        UserService userService = mock(UserService.class);

        Principal principal = mock(Principal.class);
        User user = mock(User.class);

        ProfileController controller =
                new ProfileController(profileService, userService);

        Profile expectedProfile = new Profile();
        expectedProfile.setUserId(1);
        expectedProfile.setFirstName("John");

        when(principal.getName()).thenReturn("testuser");
        when(userService.getByUserName("testuser")).thenReturn(user);
        when(user.getId()).thenReturn(1);

        when(profileService.getByUserId(1))
                .thenReturn(expectedProfile);

        // Act
        Profile result = controller.getProfile(principal);

        // Assert
        assertSame(expectedProfile, result);
        assertEquals(1, result.getUserId());
        assertEquals("John", result.getFirstName());

        verify(userService).getByUserName("testuser");
        verify(profileService).getByUserId(1);
    }

    // Issue #16: Verify authenticated user isolation
    @Test
    void getProfile_shouldReturnSeparateProfilesForDifferentUsers()
    {
        // Arrange
        ProfileService profileService = mock(ProfileService.class);
        UserService userService = mock(UserService.class);

        ProfileController controller =
                new ProfileController(profileService, userService);

        Principal firstPrincipal = mock(Principal.class);
        Principal secondPrincipal = mock(Principal.class);

        User firstUser = mock(User.class);
        User secondUser = mock(User.class);

        Profile firstProfile = new Profile();
        firstProfile.setUserId(1);
        firstProfile.setFirstName("John");

        Profile secondProfile = new Profile();
        secondProfile.setUserId(2);
        secondProfile.setFirstName("Jane");

        when(firstPrincipal.getName()).thenReturn("testuser");
        when(secondPrincipal.getName()).thenReturn("testuser2");

        when(userService.getByUserName("testuser"))
                .thenReturn(firstUser);

        when(userService.getByUserName("testuser2"))
                .thenReturn(secondUser);

        when(firstUser.getId()).thenReturn(1);
        when(secondUser.getId()).thenReturn(2);

        when(profileService.getByUserId(1))
                .thenReturn(firstProfile);

        when(profileService.getByUserId(2))
                .thenReturn(secondProfile);

        // Act
        Profile firstResult = controller.getProfile(firstPrincipal);
        Profile secondResult = controller.getProfile(secondPrincipal);

        // Assert
        assertEquals(1, firstResult.getUserId());
        assertEquals("John", firstResult.getFirstName());

        assertEquals(2, secondResult.getUserId());
        assertEquals("Jane", secondResult.getFirstName());

        assertNotSame(firstResult, secondResult);

        verify(userService).getByUserName("testuser");
        verify(userService).getByUserName("testuser2");

        verify(profileService).getByUserId(1);
        verify(profileService).getByUserId(2);
    }

    // Issue #16: Handle a missing user profile
    @Test
    void getProfile_shouldThrowExceptionWhenProfileNotFound()
    {
        // Arrange
        ProfileService profileService = mock(ProfileService.class);
        UserService userService = mock(UserService.class);

        Principal principal = mock(Principal.class);
        User user = mock(User.class);

        ProfileController controller =
                new ProfileController(profileService, userService);

        when(principal.getName()).thenReturn("testuser");
        when(userService.getByUserName("testuser")).thenReturn(user);
        when(user.getId()).thenReturn(1);

        when(profileService.getByUserId(1))
                .thenThrow(new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Profile not found"));

        // Act
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> controller.getProfile(principal)
        );

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        assertEquals("Profile not found", exception.getReason());

        verify(profileService).getByUserId(1);
    }

    // Issue #20: Update the authenticated user's profile
    @Test
    void updateProfile_shouldUpdateCurrentUsersProfile()
    {
        // Arrange
        ProfileService profileService = mock(ProfileService.class);
        UserService userService = mock(UserService.class);
        Principal principal = mock(Principal.class);
        User user = mock(User.class);

        ProfileController controller =
                new ProfileController(profileService, userService);

        Profile request = new Profile();
        request.setUserId(2);
        request.setFirstName("Test");

        Profile expected = new Profile();
        expected.setUserId(1);
        expected.setFirstName("Test");

        when(principal.getName()).thenReturn("testuser");
        when(userService.getByUserName("testuser")).thenReturn(user);
        when(user.getId()).thenReturn(1);

        when(profileService.update(1, request)).thenReturn(expected);

        // Act
        Profile result = controller.updateProfile(request, principal);

        // Assert
        assertSame(expected, result);
        assertEquals(1, result.getUserId());
        assertEquals("Test", result.getFirstName());

        verify(profileService).update(1, request);
        verify(profileService, never()).update(eq(2), any(Profile.class));
    }

    // Issue #20: Handle invalid profile input
    @Test
    void updateProfile_shouldThrowExceptionWhenInputIsInvalid()
    {
        // Arrange
        ProfileService profileService = mock(ProfileService.class);
        UserService userService = mock(UserService.class);
        Principal principal = mock(Principal.class);
        User user = mock(User.class);

        ProfileController controller =
                new ProfileController(profileService, userService);

        Profile request = new Profile();
        request.setFirstName(null);

        when(principal.getName()).thenReturn("testuser");
        when(userService.getByUserName("testuser")).thenReturn(user);
        when(user.getId()).thenReturn(1);

        when(profileService.update(1, request))
                .thenThrow(new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "First name contains an invalid value"));

        // Act
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> controller.updateProfile(request, principal)
        );

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());

        verify(profileService).update(1, request);
    }

    // Issue #20: Handle a missing profile
    @Test
    void updateProfile_shouldThrowExceptionWhenProfileNotFound()
    {
        // Arrange
        ProfileService profileService = mock(ProfileService.class);
        UserService userService = mock(UserService.class);
        Principal principal = mock(Principal.class);
        User user = mock(User.class);

        ProfileController controller =
                new ProfileController(profileService, userService);

        Profile request = new Profile();

        when(principal.getName()).thenReturn("testuser");
        when(userService.getByUserName("testuser")).thenReturn(user);
        when(user.getId()).thenReturn(1);

        when(profileService.update(1, request))
                .thenThrow(new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Profile not found"));

        // Act
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> controller.updateProfile(request, principal)
        );

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());

        verify(profileService).update(1, request);
    }
}