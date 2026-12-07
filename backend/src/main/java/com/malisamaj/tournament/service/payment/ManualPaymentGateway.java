package com.malisamaj.tournament.service.payment;

import com.malisamaj.tournament.entity.Payment;
import com.malisamaj.tournament.entity.PaymentMethod;
import com.malisamaj.tournament.exception.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * The only gateway in version 1: payments are verified by an admin by hand.
 * There is no online checkout, so creating an order is not supported and nothing is ever auto-verified.
 */
@Service
public class ManualPaymentGateway implements PaymentGateway {

    @Override
    public PaymentMethod method() {
        return PaymentMethod.MANUAL;
    }

    @Override
    public String createOrder(Payment payment) {
        throw new ApiException(HttpStatus.NOT_IMPLEMENTED, "Online payment is not available yet.");
    }

    @Override
    public boolean verifyCallback(Payment payment, Map<String, String> callbackData) {
        return false; // nothing is ever marked as paid automatically
    }
}
