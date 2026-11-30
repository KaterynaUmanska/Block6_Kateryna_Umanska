package org.example.block6.controller;

import org.example.block6.dto.ProfileDto;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ProfileController {

    @GetMapping("/profile")
    public ProfileDto getProfile(
            @AuthenticationPrincipal OidcUser user) {

        return new ProfileDto(
                user.getIdToken().getFullName(),
                user.getIdToken().getEmail()
        );
    }
}
