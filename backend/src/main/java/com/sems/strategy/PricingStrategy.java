package com.sems.strategy;

import com.sems.entity.Event;
import com.sems.entity.TicketTier;
import java.math.BigDecimal;

/**
 * OOP Polymorphism (Strategy Pattern):
 * Computes unit ticket price dynamically based on pricing mode.
 */
public interface PricingStrategy {
    BigDecimal calculateUnitPrice(Event event, TicketTier tier);
    String getLabel();
}
