
package com.malisamaj.tournament.dto;

import com.malisamaj.tournament.entity.BattingStyle;
import com.malisamaj.tournament.entity.BowlingStyle;
import com.malisamaj.tournament.entity.PlayingRole;
import com.malisamaj.tournament.entity.TShirtSize;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record UpdateMyProfileRequest(

        @NotBlank
        @Size(min = 2, max = 100)
        String fullName,

        @NotNull
        @Past
        LocalDate dateOfBirth,

        @Email
        @Size(max = 150)
        String email,

        @NotBlank
        @Size(max = 300)
        String address,

        @NotBlank
        @Size(max = 100)
        String city,

        @NotNull
        TShirtSize tshirtSize,

        @NotNull
        PlayingRole playingRole,

        @NotNull
        BattingStyle battingStyle,

        @NotNull
        BowlingStyle bowlingStyle

) {
}
