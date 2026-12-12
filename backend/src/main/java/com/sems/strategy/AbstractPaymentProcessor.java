package com.sems.strategy;

import com.sems.entity.Payment;
import com.sems.entity.enums.PaymentStatus;
import java.math.BigDecimal;
import java.util.UUID;

/**
 * OOP Abstraction (Template Method Pattern):
 * Handles validation, transaction reference generation, and Payment construction.
 */
public abstract class AbstractPaymentProcessor implements PaymentProcessor {

    @Override
    public final Payment process(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Payment amount must be non-negative");
        }
        String gatewayRef = executeCharge(amount);

        Payment payment = new Payment();
        payment.setAmount(amount);
        payment.setPaymentMethod(supports());
        payment.setTransactionReference(gatewayRef);
        payment.setStatus(PaymentStatus.SUCCESS);
        return payment;
    }

    protected String generateReference(String prefix) {
        return prefix + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    protected abstract String executeCharge(BigDecimal amount);
}
