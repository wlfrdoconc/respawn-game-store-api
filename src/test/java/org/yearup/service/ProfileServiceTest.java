package org.yearup.service;

import org.junit.jupiter.api.Test;
import org.yearup.models.Profile;
import org.yearup.repository.ProfileRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ProfileServiceTest
{
    // Issue #16: Retrieve an existing profile
    @Test
    void getByUserId_shouldReturnExistingProfile()
    {
        // Arrange
        ProfileRepository repository = mock(ProfileRepository.class);
        ProfileService service = new ProfileService(repository);

        Profile profile = new Profile();
        profile.setUserId(1);
        profile.setFirstName("Will");
        profile.setLastName("Smith");

        when(repository.findById(1))
                .thenReturn(Optional.of(profile));

        // Act
        Profile result = service.getByUserId(1);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getUserId());
        assertEquals("Will", result.getFirstName());
        assertEquals("Smith", result.getLastName());

        verify(repository).findById(1);
    }

    // Issue #16: Handle a missing profile
    @Test
    void getByUserId_shouldThrowExceptionWhenProfileNotFound()
    {
        // Arrange
        ProfileRepository repository = mock(ProfileRepository.class);
        ProfileService service = new ProfileService(repository);

        when(repository.findById(999))
                .thenReturn(Optional.empty());

        // Act
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.getByUserId(999)
        );

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        assertEquals("Profile not found", exception.getReason());

        verify(repository).findById(999);
    }

    // Issue #16: Verify user isolation
    @Test
    void getByUserId_shouldKeepUserProfilesSeparate()
    {
        // Arrange
        ProfileRepository repository = mock(ProfileRepository.class);
        ProfileService service = new ProfileService(repository);

        Profile firstProfile = new Profile();
        firstProfile.setUserId(1);
        firstProfile.setFirstName("John");

        Profile secondProfile = new Profile();
        secondProfile.setUserId(2);
        secondProfile.setFirstName("Jane");

        when(repository.findById(1))
                .thenReturn(Optional.of(firstProfile));

        when(repository.findById(2))
                .thenReturn(Optional.of(secondProfile));

        // Act
        Profile firstResult = service.getByUserId(1);
        Profile secondResult = service.getByUserId(2);

        // Assert
        assertEquals(1, firstResult.getUserId());
        assertEquals("John", firstResult.getFirstName());

        assertEquals(2, secondResult.getUserId());
        assertEquals("Jane", secondResult.getFirstName());

        assertNotSame(firstResult, secondResult);

        verify(repository).findById(1);
        verify(repository).findById(2);
    }

    // Verify existing profile creation functionality
    @Test
    void create_shouldSaveAndReturnProfile()
    {
        // Arrange
        ProfileRepository repository = mock(ProfileRepository.class);
        ProfileService service = new ProfileService(repository);

        Profile profile = new Profile();
        profile.setUserId(1);

        when(repository.save(profile)).thenReturn(profile);

        // Act
        Profile result = service.create(profile);

        // Assert
        assertNotNull(result);
        assertSame(profile, result);
        assertEquals(1, result.getUserId());

        verify(repository).save(profile);
    }
}