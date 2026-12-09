
package com.malisamaj.tournament.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "payments")
@Getter
@Setter
public class Payment extends BaseEntity {

    @Column(nullable = false)
    private Integer amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PaymentStatus status = PaymentStatus.PENDING;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PaymentMethod method = PaymentMethod.MANUAL;

    @Column(length = 100)
    private String transactionReference;

    @Column(length = 100)
    private String gatewayOrderId;

    @Column(length = 100)
    private String gatewayPaymentId;

    @Column(length = 50)
    private String verifiedBy;

    private Instant verifiedAt;

    // Cloudinary image public ID
    @Column(length = 255)
    private String paymentProofPublicId;

    // Cloudinary image URL
    @Column(length = 1000)
    private String paymentProofUrl;

    // Receipt upload timestamp
    private Instant paymentProofUploadedAt;
}
