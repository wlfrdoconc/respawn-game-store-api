package org.yearup.service;

import org.springframework.stereotype.Service;
import org.yearup.models.Profile;
import org.yearup.repository.ProfileRepository;
// Provides HTTP status codes
import org.springframework.http.HttpStatus;
// Throws exceptions with specific HTTP status codes
import org.springframework.web.server.ResponseStatusException;
// Ensures profile updates execute within a single transaction
import org.springframework.transaction.annotation.Transactional;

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

    // Issue #20: Update the current user's profile
    @Transactional
    public Profile update(int userId, Profile profile)
    {
        // Retrieve the existing profile belonging to the current user
        Profile existingProfile = getByUserId(userId);

        // Validate editable profile fields
        validateField("First name", profile.getFirstName());
        validateField("Last name", profile.getLastName());
        validateField("Phone", profile.getPhone());
        validateField("Email", profile.getEmail());
        validateField("Address", profile.getAddress());
        validateField("City", profile.getCity());
        validateField("State", profile.getState());
        validateField("Zip", profile.getZip());

        // Update contact information
        existingProfile.setFirstName(profile.getFirstName());
        existingProfile.setLastName(profile.getLastName());
        existingProfile.setPhone(profile.getPhone());
        existingProfile.setEmail(profile.getEmail());

        // Update shipping information
        existingProfile.setAddress(profile.getAddress());
        existingProfile.setCity(profile.getCity());
        existingProfile.setState(profile.getState());
        existingProfile.setZip(profile.getZip());

        // Save and return the updated profile
        return profileRepository.save(existingProfile);
    }

    // Validate that profile fields are not null or too long
    private void validateField(String fieldName, String value)
    {
        if (value == null || value.length() > 255)
        {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    fieldName + " contains an invalid value");
        }
    }

}
