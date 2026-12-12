package com.sems.strategy;

import com.sems.entity.Event;
import com.sems.entity.TicketTier;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
public class DynamicDemandPricingStrategy implements PricingStrategy {
    @Override
    public BigDecimal calculateUnitPrice(Event event, TicketTier tier) {
        double occupancy = tier.getOccupancyRate();
        BigDecimal multiplier = BigDecimal.ONE;
        if (occupancy >= 0.80) {
            multiplier = new BigDecimal("1.25"); // High demand surge
        } else if (occupancy >= 0.50) {
            multiplier = new BigDecimal("1.10"); // Moderate demand uplift
        }
        return tier.getBasePrice()
                .multiply(multiplier)
                .setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public String getLabel() {
        return "Smart Dynamic Demand";
    }
}
