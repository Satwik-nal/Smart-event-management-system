package com.sems.strategy;

import com.sems.entity.Event;
import com.sems.entity.TicketTier;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;

@Component
public class EarlyBirdPricingStrategy implements PricingStrategy {
    @Override
    public BigDecimal calculateUnitPrice(Event event, TicketTier tier) {
        long daysUntilStart = Duration.between(LocalDateTime.now(), event.getStartTime()).toDays();
        if (daysUntilStart >= 14) {
            return tier.getBasePrice()
                    .multiply(new BigDecimal("0.85"))
                    .setScale(2, RoundingMode.HALF_UP);
        }
        return tier.getBasePrice();
    }

    @Override
    public String getLabel() {
        return "Early Bird (15% Off >=14d)";
    }
}
