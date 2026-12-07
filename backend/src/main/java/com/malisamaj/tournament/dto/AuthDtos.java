package com.malisamaj.tournament.dto;

import com.malisamaj.tournament.entity.BattingStyle;
import com.malisamaj.tournament.entity.BowlingStyle;
import com.malisamaj.tournament.entity.PlayingRole;
import com.malisamaj.tournament.entity.TShirtSize;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/** Request and response objects for registration and login. */
public final class AuthDtos {

    private AuthDtos() {
    }

    /** Sent together with the photograph as multipart/form-data (part name "data"). */
    public record RegisterRequest(
            @NotBlank(message = "Full name is required")
            @Size(min = 2, max = 100, message = "Full name must be 2 to 100 characters")
            String fullName,

            @NotBlank(message = "Mobile number is required")
            @Pattern(regexp = "^[6-9]\\d{9}$", message = "Enter a valid 10-digit mobile number")
            String mobile,

            @NotNull(message = "Date of birth is required")
            @Past(message = "Date of birth must be in the past")
            LocalDate dateOfBirth,

            @Email(message = "Enter a valid email address")
            @Size(max = 150, message = "Email is too long")
            String email,

            @NotBlank(message = "Address is required")
            @Size(max = 300, message = "Address must be at most 300 characters")
            String address,

            @NotBlank(message = "City is required")
            @Size(max = 100, message = "City must be at most 100 characters")
            String city,

            @NotNull(message = "T-shirt size is required")
            TShirtSize tshirtSize,

            @NotNull(message = "Playing role is required")
            PlayingRole playingRole,

            @NotNull(message = "Batting style is required")
            BattingStyle battingStyle,

            @NotNull(message = "Bowling style is required")
            BowlingStyle bowlingStyle,

            @NotBlank(message = "Password is required")
            @Size(min = 8, max = 64, message = "Password must be 8 to 64 characters")
            String password,

            @NotBlank(message = "Please confirm your password")
            String confirmPassword,

            @AssertTrue(message = "You must agree to the tournament rules")
            boolean agreedToRules
    ) {
    }

    public record LoginRequest(
            @NotBlank(message = "Mobile number / username is required") String username,
            @NotBlank(message = "Password is required") String password
    ) {
    }

    public record AuthResponse(String token, String role, String username, String name) {
    }
}
