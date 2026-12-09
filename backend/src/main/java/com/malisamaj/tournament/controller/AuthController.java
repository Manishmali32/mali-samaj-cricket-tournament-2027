
package com.malisamaj.tournament.controller;

import com.malisamaj.tournament.dto.AuthDtos.AuthResponse;
import com.malisamaj.tournament.dto.AuthDtos.LoginRequest;
import com.malisamaj.tournament.dto.AuthDtos.RegisterRequest;
import com.malisamaj.tournament.entity.Role;
import com.malisamaj.tournament.entity.User;
import com.malisamaj.tournament.service.AuthService;
import com.malisamaj.tournament.service.RegistrationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final RegistrationService registrationService;

    @PostMapping(
            value = "/register",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<AuthResponse> register(
            @Valid @RequestPart("data") RegisterRequest data,
            @RequestPart("photo") MultipartFile photo,
            @RequestPart("paymentReceipt") MultipartFile paymentReceipt
    ) {

        User user = registrationService.registerNewPlayer(
                data,
                photo,
                paymentReceipt
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(authService.toResponse(user));
    }

    @PostMapping("/login")
    public AuthResponse login(
            @Valid @RequestBody LoginRequest request
    ) {
        return authService.login(request, Role.PLAYER);
    }

    @PostMapping("/admin/login")
    public AuthResponse adminLogin(
            @Valid @RequestBody LoginRequest request
    ) {
        return authService.login(request, Role.ADMIN);
    }
}
