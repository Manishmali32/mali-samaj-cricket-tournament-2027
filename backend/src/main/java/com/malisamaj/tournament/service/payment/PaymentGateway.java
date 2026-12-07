package com.malisamaj.tournament.service.payment;

import com.malisamaj.tournament.entity.Payment;
import com.malisamaj.tournament.entity.PaymentMethod;

import java.util.Map;

/**
 * Extension point for online payments.
 *
 * HOW TO ADD RAZORPAY LATER (no other code needs to change):
 *  1. Create RazorpayPaymentGateway implements PaymentGateway and make it a @Service.
 *  2. createOrder(): call Razorpay to create an order, save its id in payment.gatewayOrderId.
 *  3. verifyCallback(): verify Razorpay's signature on the SERVER. Only if it is valid return true.
 *  4. Add a small controller + a PaymentService method that marks the payment PAID after step 3 succeeds.
 * The columns gatewayOrderId and gatewayPaymentId already exist on the payments table.
 */
public interface PaymentGateway {

    PaymentMethod method();

    /** Creates a payment order at the gateway. Returns the gateway's order id. */
    String createOrder(Payment payment);

    /** Verifies the data the gateway sent back. Must be true ONLY for a genuinely successful payment. */
    boolean verifyCallback(Payment payment, Map<String, String> callbackData);
}
