package com.malisamaj.tournament.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Table(name = "players")
@Getter
@Setter
public class Player extends BaseEntity {

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(nullable = false, length = 100)
    private String fullName;

    /** 10 digit Indian mobile number. Unique: this prevents duplicate registrations. */
    @Column(nullable = false, unique = true, length = 10)
    private String mobile;

    @Column(nullable = false)
    private LocalDate dateOfBirth;

    @Column(length = 150)
    private String email;

    @Column(nullable = false, length = 300)
    private String address;

    @Column(nullable = false, length = 100)
    private String city;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private TShirtSize tshirtSize;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PlayingRole playingRole;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private BattingStyle battingStyle;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private BowlingStyle bowlingStyle;

    /** Only the image URL and storage public id are stored, never the image itself. */
    @Column(nullable = false, length = 500)
    private String photoUrl;

    @Column(nullable = false, length = 255)
    private String photoPublicId;
}
