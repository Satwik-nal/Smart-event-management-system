package com.sems.strategy;

import com.sems.entity.enums.PaymentMethod;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;

@Component
public class UpiPaymentProcessor extends AbstractPaymentProcessor {
    @Override
    public PaymentMethod supports() {
        return PaymentMethod.UPI;
    }

    @Override
    protected String executeCharge(BigDecimal amount) {
        // Integration hook for Razorpay / UPI Gateway
        return generateReference("UPI");
    }
}
