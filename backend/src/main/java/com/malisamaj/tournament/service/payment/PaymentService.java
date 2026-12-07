
package com.malisamaj.tournament.service.payment;

import com.malisamaj.tournament.entity.Payment;
import com.malisamaj.tournament.entity.PaymentMethod;
import com.malisamaj.tournament.entity.PaymentStatus;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;

/**
 * The ONLY place where a payment's status is changed.
 * Admin verifies the actual received payment before marking it PAID.
 */
@Service
public class PaymentService {

    private final int registrationFee;

    public PaymentService(@Value("${app.registration-fee:300}") int registrationFee) {
        this.registrationFee = registrationFee;
    }

    public int getRegistrationFee() {
        return registrationFee;
    }

    /** Every new registration starts with a PENDING payment of the registration fee. */
    public Payment newPendingPayment() {
        Payment payment = new Payment();
        payment.setAmount(registrationFee);
        payment.setStatus(PaymentStatus.PENDING);
        payment.setMethod(PaymentMethod.MANUAL);
        return payment;
    }

    /** Admin updates payment status after checking the money really arrived. */
    public void applyManualStatus(
            Payment payment,
            PaymentStatus newStatus,
            String reference,
            String adminUsername
    ) {
        if (newStatus == PaymentStatus.PAID) {
            payment.setStatus(PaymentStatus.PAID);
            payment.setMethod(PaymentMethod.MANUAL);
            payment.setVerifiedBy(adminUsername);
            payment.setVerifiedAt(Instant.now());
        } else {
            payment.setStatus(newStatus);
            payment.setVerifiedBy(null);
            payment.setVerifiedAt(null);
        }
    }
}
