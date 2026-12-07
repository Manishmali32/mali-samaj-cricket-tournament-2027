
package com.malisamaj.tournament.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "tournament_settings")
@Getter
@Setter
public class TournamentSettings extends BaseEntity {
    
    @Column(length = 1000)
private String qrImageUrl;

    @Column(nullable = false, length = 100)
    private String tournamentDate;

    @Column(nullable = false, length = 150)
    private String tournamentLocation;

    @Column(nullable = false)
    private boolean registrationOpen = true;

    @Column(nullable = false, length = 5000)
    private String rules;

    // UPI payment settings
    @Column(length = 100)
    private String upiId;

    @Column(length = 150)
    private String receiverName;

    // QR image URL will be added in the next step
}
