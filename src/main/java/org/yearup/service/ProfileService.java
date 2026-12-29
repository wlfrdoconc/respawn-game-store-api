package org.yearup.service;

import org.springframework.stereotype.Service;
import org.yearup.models.Profile;
import org.yearup.repository.ProfileRepository;
// Provides HTTP status codes
import org.springframework.http.HttpStatus;
// Throws exceptions with specific HTTP status codes
import org.springframework.web.server.ResponseStatusException;

@Service
public class ProfileService
{
    private final ProfileRepository profileRepository;

    public ProfileService(ProfileRepository profileRepository) {
        this.profileRepository = profileRepository;
    }

    public Profile create(Profile profile) {
        return profileRepository.save(profile);
    }

    // Issue #16: Retrieve the current user's profile
    public Profile getByUserId(int userId)
    {
        // Find the profile using the user's ID
        // Return 404 Not Found if the profile does not exist
        return profileRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Profile not found"));
    }

}
