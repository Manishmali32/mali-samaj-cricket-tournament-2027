package com.malisamaj.tournament.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

/**
 * Registration fee payment record.
 * The gateway* columns are empty for now and are reserved for a future Razorpay integration.
 */
@Entity
@Table(name = "payments")
@Getter
@Setter
public class Payment extends BaseEntity {

    /** Amount in rupees. */
    @Column(nullable = false)
    private Integer amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PaymentStatus status = PaymentStatus.PENDING;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PaymentMethod method = PaymentMethod.MANUAL;

    /** Reference entered by the admin when verifying manually (UPI ref, receipt no., ...). */
    @Column(length = 100)
    private String transactionReference;

    @Column(length = 100)
    private String gatewayOrderId;

    @Column(length = 100)
    private String gatewayPaymentId;

    @Column(length = 50)
    private String verifiedBy;

    private Instant verifiedAt;
    @Column(length = 255)
private String paymentProofPublicId;

private Instant paymentProofUploadedAt;
}
