package com.malisamaj.tournament.controller;

import com.malisamaj.tournament.dto.PlayerDtos.MyRegistration;
import com.malisamaj.tournament.security.AuthUser;
import com.malisamaj.tournament.service.RegistrationService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/registrations")
@RequiredArgsConstructor
public class RegistrationController {

    private final RegistrationService registrationService;

    /** Everything the player dashboard shows: registration, payment and eligibility status. */
    @GetMapping("/me")
    public MyRegistration mine(@AuthenticationPrincipal AuthUser user) {
        return registrationService.getMyRegistration(user.id());
    }
}
