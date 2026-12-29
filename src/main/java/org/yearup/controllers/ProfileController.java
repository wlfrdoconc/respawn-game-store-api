package org.yearup.controllers;

import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.yearup.models.Profile;
import org.yearup.models.User;
import org.yearup.service.ProfileService;
import org.yearup.service.UserService;

import java.security.Principal;

@RestController
@RequestMapping("/profile")
@CrossOrigin
@PreAuthorize("isAuthenticated()")
public class ProfileController
{
    private final ProfileService profileService;
    private final UserService userService;

    public ProfileController(ProfileService profileService, UserService userService) {
        this.profileService = profileService;
        this.userService = userService;
    }

    // Issue #16: Retrieve the current user's profile
    // GET /profile
    @GetMapping
    public Profile getProfile(Principal principal)
    {
        // Get the currently logged-in user's username
        String userName = principal.getName();

        // Retrieve the user from the database
        User user = userService.getByUserName(userName);

        // Retrieve the authenticated user's ID
        int userId = user.getId();

        // Return the current user's profile
        return profileService.getByUserId(userId);
    }

    // Issue #20: Update the current user's profile
    // PUT /profile
    @PutMapping
    public Profile updateProfile(
            @RequestBody Profile profile,
            Principal principal)
    {
        // Get the currently logged-in user's username
        String userName = principal.getName();

        // Retrieve the authenticated user from the database
        User user = userService.getByUserName(userName);

        // Retrieve the authenticated user's ID
        int userId = user.getId();

        // Update and return the current user's profile
        return profileService.update(userId, profile);
    }
}