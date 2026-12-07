package com.malisamaj.tournament.dto;

import com.malisamaj.tournament.entity.AuctionEligibility;
import com.malisamaj.tournament.entity.BattingStyle;
import com.malisamaj.tournament.entity.BowlingStyle;
import com.malisamaj.tournament.entity.PaymentStatus;
import com.malisamaj.tournament.entity.PlayingRole;
import com.malisamaj.tournament.entity.RegistrationStatus;
import com.malisamaj.tournament.entity.TShirtSize;

import java.time.Instant;
import java.time.LocalDate;

public final class PlayerDtos {

    private PlayerDtos() {
    }

    /** The logged-in player's own details. */
    public record PlayerProfile(
            Long id, String fullName, String mobile, LocalDate dateOfBirth, String email,
            String address, String city, TShirtSize tshirtSize, PlayingRole playingRole,
            BattingStyle battingStyle, BowlingStyle bowlingStyle, String photoUrl) {
    }

    /** Payment information a player is allowed to see. */
    public record PaymentSummary(Integer amount, PaymentStatus status) {
    }

    /** Everything shown on the player dashboard. */
    public record MyRegistration(
            Long registrationId, String registrationNumber, RegistrationStatus status,
            String rejectionReason, AuctionEligibility auctionEligibility,
            PaymentSummary payment, PlayerProfile player, Instant registeredAt) {
    }

    /**
     * Safe for public viewing. Deliberately has NO mobile number, address, email,
     * date of birth, T-shirt size or payment information.
     */
    public record PublicPlayer(
            Long id, String fullName, String city, PlayingRole playingRole,
            BattingStyle battingStyle, BowlingStyle bowlingStyle, String photoUrl) {
    }

    public record ImageUploadResponse(String url, String publicId) {
    }
}
