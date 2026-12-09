
package com.malisamaj.tournament.dto;

import com.malisamaj.tournament.entity.AuctionEligibility;
import com.malisamaj.tournament.entity.BattingStyle;
import com.malisamaj.tournament.entity.BowlingStyle;
import com.malisamaj.tournament.entity.PaymentStatus;
import com.malisamaj.tournament.entity.PlayingRole;
import com.malisamaj.tournament.entity.RegistrationStatus;
import com.malisamaj.tournament.entity.TShirtSize;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.time.LocalDate;

public final class PlayerDtos {

    private PlayerDtos() {
    }

    public record PlayerProfile(
            Long id, String fullName, String mobile, LocalDate dateOfBirth, String email,
            String address, String city, TShirtSize tshirtSize, PlayingRole playingRole,
            BattingStyle battingStyle, BowlingStyle bowlingStyle, String photoUrl) {
    }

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

    public record PaymentSummary(Integer amount, PaymentStatus status) {
    }

    public record MyRegistration(
            Long registrationId, String registrationNumber, RegistrationStatus status,
            String rejectionReason, AuctionEligibility auctionEligibility,
            PaymentSummary payment, PlayerProfile player, Instant registeredAt) {
    }

    public record PublicPlayer(
            Long id, String fullName, String city, PlayingRole playingRole,
            BattingStyle battingStyle, BowlingStyle bowlingStyle, String photoUrl) {
    }

    public record ImageUploadResponse(String url, String publicId) {
    }
}
