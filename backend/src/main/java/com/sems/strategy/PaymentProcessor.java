package com.sems.strategy;

import com.sems.entity.Payment;
import com.sems.entity.enums.PaymentMethod;
import java.math.BigDecimal;

public interface PaymentProcessor {
    PaymentMethod supports();
    Payment process(BigDecimal amount);
}
