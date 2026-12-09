
package com.malisamaj.tournament.dto;

import com.malisamaj.tournament.entity.AuctionEligibility;
import com.malisamaj.tournament.entity.BattingStyle;
import com.malisamaj.tournament.entity.BowlingStyle;
import com.malisamaj.tournament.entity.PaymentStatus;
import com.malisamaj.tournament.entity.PlayingRole;
import com.malisamaj.tournament.entity.RegistrationStatus;
import com.malisamaj.tournament.entity.TShirtSize;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Map;

public final class AdminDtos {

    private AdminDtos() {
    }

    public record DashboardStats(
            long totalPlayers, long pendingRegistrations, long approvedRegistrations,
            long rejectedRegistrations, long paidPlayers, long eligiblePlayers,
            Map<String, Long> tshirtDistribution, Map<String, Long> roleDistribution,
            boolean registrationOpen) {
    }

    /** Complete player information for admins. */
    public record AdminPlayer(
            Long playerId, Long registrationId, Long paymentId, String registrationNumber,
            String fullName, String mobile, LocalDate dateOfBirth, String email,
            String address, String city, TShirtSize tshirtSize, PlayingRole playingRole,
            BattingStyle battingStyle, BowlingStyle bowlingStyle, String photoUrl,
            RegistrationStatus registrationStatus, String rejectionReason,
            PaymentStatus paymentStatus, Integer paymentAmount, String paymentReference,
            String paymentProofUrl,
            AuctionEligibility auctionEligibility, Instant registeredAt) {
    }

    public record RejectRequest(
            @Size(max = 300, message = "Reason must be at most 300 characters")
            String reason) {
    }

    public record PaymentStatusRequest(
            @NotNull(message = "Payment status is required") PaymentStatus status,
            @Size(max = 100, message = "Reference must be at most 100 characters")
            String reference) {
    }

    public record EligibilityRequest(
            @NotNull(message = "Eligibility is required")
            AuctionEligibility eligibility) {
    }
}
