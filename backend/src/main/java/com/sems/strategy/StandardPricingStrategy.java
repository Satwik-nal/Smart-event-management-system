package com.sems.strategy;

import com.sems.entity.Event;
import com.sems.entity.TicketTier;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;

@Component
public class StandardPricingStrategy implements PricingStrategy {
    @Override
    public BigDecimal calculateUnitPrice(Event event, TicketTier tier) {
        return tier.getBasePrice();
    }

    @Override
    public String getLabel() {
        return "Standard Pricing";
    }
}
