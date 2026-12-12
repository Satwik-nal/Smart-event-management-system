package com.sems.strategy;

import com.sems.entity.enums.PaymentMethod;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;

@Component
public class CardPaymentProcessor extends AbstractPaymentProcessor {
    @Override
    public PaymentMethod supports() {
        return PaymentMethod.CARD;
    }

    @Override
    protected String executeCharge(BigDecimal amount) {
        // Integration hook for Stripe / Card Gateway
        return generateReference("CARD");
    }
}
