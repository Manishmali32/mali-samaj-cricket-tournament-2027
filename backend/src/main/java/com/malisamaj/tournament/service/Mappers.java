
package com.malisamaj.tournament.service;

import com.malisamaj.tournament.dto.AdminDtos.AdminPlayer;
import com.malisamaj.tournament.dto.PlayerDtos.MyRegistration;
import com.malisamaj.tournament.dto.PlayerDtos.PaymentSummary;
import com.malisamaj.tournament.dto.PlayerDtos.PlayerProfile;
import com.malisamaj.tournament.dto.PlayerDtos.PublicPlayer;
import com.malisamaj.tournament.entity.Payment;
import com.malisamaj.tournament.entity.Player;
import com.malisamaj.tournament.entity.Registration;

public final class Mappers {

    private Mappers() {
    }

    public static PlayerProfile toProfile(Player p) {
        return new PlayerProfile(
                p.getId(),
                p.getFullName(),
                p.getMobile(),
                p.getDateOfBirth(),
                p.getEmail(),
                p.getAddress(),
                p.getCity(),
                p.getTshirtSize(),
                p.getPlayingRole(),
                p.getBattingStyle(),
                p.getBowlingStyle(),
                p.getPhotoUrl()
        );
    }

    public static PublicPlayer toPublic(Registration r) {
        Player p = r.getPlayer();

        return new PublicPlayer(
                p.getId(),
                p.getFullName(),
                p.getCity(),
                p.getPlayingRole(),
                p.getBattingStyle(),
                p.getBowlingStyle(),
                p.getPhotoUrl()
        );
    }

    public static MyRegistration toMyRegistration(Registration r) {
        Payment pay = r.getPayment();

        return new MyRegistration(
                r.getId(),
                r.getRegistrationNumber(),
                r.getStatus(),
                r.getRejectionReason(),
                r.getAuctionEligibility(),
                new PaymentSummary(pay.getAmount(), pay.getStatus()),
                toProfile(r.getPlayer()),
                r.getCreatedAt()
        );
    }

    public static AdminPlayer toAdmin(Registration r) {
        Player p = r.getPlayer();
        Payment pay = r.getPayment();

        return new AdminPlayer(
                p.getId(),
                r.getId(),
                pay.getId(),
                r.getRegistrationNumber(),
                p.getFullName(),
                p.getMobile(),
                p.getDateOfBirth(),
                p.getEmail(),
                p.getAddress(),
                p.getCity(),
                p.getTshirtSize(),
                p.getPlayingRole(),
                p.getBattingStyle(),
                p.getBowlingStyle(),
                p.getPhotoUrl(),
                r.getStatus(),
                r.getRejectionReason(),
                pay.getStatus(),
                pay.getAmount(),
                pay.getTransactionReference(),
                pay.getPaymentProofUrl(),
                r.getAuctionEligibility(),
                r.getCreatedAt()
        );
    }
}
