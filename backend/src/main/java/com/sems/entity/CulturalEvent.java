package com.sems.entity;

import com.sems.strategy.PricingStrategy;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * OOP Polymorphism: CulturalEvent applies festive group discounts (10% off for 4+ passes).
 */
@Entity
@Table(name = "cultural_events")
@DiscriminatorValue("CULTURAL")
public class CulturalEvent extends Event {

    @Column(nullable = false, length = 150)
    private String headliner = "Featured Artists";

    @Column(name = "age_restriction", nullable = false, length = 40)
    private String ageRestriction = "All Ages";

    @Column(name = "dress_code", length = 80)
    private String dressCode = "Smart Casual";

    @Override
    public BigDecimal calculateFee(TicketTier tier, int quantity, PricingStrategy strategy) {
        BigDecimal unit = strategy.calculateUnitPrice(this, tier);
        BigDecimal total = unit.multiply(BigDecimal.valueOf(quantity));
        if (quantity >= 4) {
            total = total.multiply(new BigDecimal("0.90")).setScale(2, RoundingMode.HALF_UP);
        }
        return total.setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public String getEventRules() {
        return "Headliner: " + headliner + " | " + ageRestriction
                + " | Dress Code: " + dressCode + " | 10% Squad Pass discount (4+)";
    }

    @Override
    public String getEventKind() {
        return "CULTURAL";
    }

    public String getHeadliner() { return headliner; }
    public void setHeadliner(String headliner) { this.headliner = headliner; }

    public String getAgeRestriction() { return ageRestriction; }
    public void setAgeRestriction(String ageRestriction) { this.ageRestriction = ageRestriction; }

    public String getDressCode() { return dressCode; }
    public void setDressCode(String dressCode) { this.dressCode = dressCode; }
}
