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

    // Issue #20: Update an existing profile
    @Test
    void update_shouldSaveUpdatedProfile()
    {
        // Arrange
        ProfileRepository repository = mock(ProfileRepository.class);
        ProfileService service = new ProfileService(repository);

        Profile existing = new Profile();
        existing.setUserId(1);

        Profile updated = new Profile(
                1, "Test", "User", "408-555-0100",
                "test@example.com", "123 Test Street",
                "San Jose", "CA", "95112");

        when(repository.findById(1))
                .thenReturn(Optional.of(existing));

        when(repository.save(existing)).thenReturn(existing);

        // Act
        Profile result = service.update(1, updated);

        // Assert
        assertEquals(1, result.getUserId());
        assertEquals("Test", result.getFirstName());
        assertEquals("User", result.getLastName());
        assertEquals("408-555-0100", result.getPhone());
        assertEquals("test@example.com", result.getEmail());
        assertEquals("123 Test Street", result.getAddress());
        assertEquals("San Jose", result.getCity());
        assertEquals("CA", result.getState());
        assertEquals("95112", result.getZip());

        verify(repository).save(existing);
    }

    // Issue #20: Prevent changes to profile ownership
    @Test
    void update_shouldIgnoreSuppliedUserId()
    {
        // Arrange
        ProfileRepository repository = mock(ProfileRepository.class);
        ProfileService service = new ProfileService(repository);

        Profile existing = new Profile();
        existing.setUserId(1);

        Profile updated = new Profile();
        updated.setUserId(2);
        updated.setFirstName("Updated");

        when(repository.findById(1))
                .thenReturn(Optional.of(existing));

        when(repository.save(existing)).thenReturn(existing);

        // Act
        Profile result = service.update(1, updated);

        // Assert
        assertEquals(1, result.getUserId());
        assertEquals("Updated", result.getFirstName());

        verify(repository).findById(1);
        verify(repository, never()).findById(2);
        verify(repository).save(existing);
    }

    // Issue #20: Reject null profile fields
    @Test
    void update_shouldRejectNullFields()
    {
        // Arrange
        ProfileRepository repository = mock(ProfileRepository.class);
        ProfileService service = new ProfileService(repository);

        Profile existing = new Profile();
        existing.setUserId(1);
        existing.setFirstName("Original");

        Profile updated = new Profile();
        updated.setFirstName(null);

        when(repository.findById(1))
                .thenReturn(Optional.of(existing));

        // Act
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.update(1, updated)
        );

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        assertEquals("Original", existing.getFirstName());

        verify(repository, never()).save(any(Profile.class));
    }

    // Issue #20: Reject fields exceeding the maximum length
    @Test
    void update_shouldRejectFieldsExceedingMaximumLength()
    {
        // Arrange
        ProfileRepository repository = mock(ProfileRepository.class);
        ProfileService service = new ProfileService(repository);

        Profile existing = new Profile();
        existing.setUserId(1);

        Profile updated = new Profile();
        updated.setFirstName("A".repeat(256));

        when(repository.findById(1))
                .thenReturn(Optional.of(existing));

        // Act
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.update(1, updated)
        );

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());

        verify(repository, never()).save(any(Profile.class));
    }

    // Issue #20: Handle a nonexistent profile
    @Test
    void update_shouldThrowExceptionWhenProfileNotFound()
    {
        // Arrange
        ProfileRepository repository = mock(ProfileRepository.class);
        ProfileService service = new ProfileService(repository);

        Profile updated = new Profile();

        when(repository.findById(999))
                .thenReturn(Optional.empty());

        // Act
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.update(999, updated)
        );

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());

        verify(repository, never()).save(any(Profile.class));
    }
}