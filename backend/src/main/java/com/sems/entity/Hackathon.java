package com.sems.entity;

import com.sems.strategy.PricingStrategy;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * OOP Polymorphism: Hackathon applies team-size rules and 15% team discount for 2+ hackers.
 */
@Entity
@Table(name = "hackathon_events")
@DiscriminatorValue("HACKATHON")
public class Hackathon extends Event {

    @Column(nullable = false, length = 150)
    private String theme = "Open Innovation";

    @Column(name = "min_team_size", nullable = false)
    private int minTeamSize = 2;

    @Column(name = "max_team_size", nullable = false)
    private int maxTeamSize = 4;

    @Column(name = "prize_pool", nullable = false, precision = 12, scale = 2)
    private BigDecimal prizePool = new BigDecimal("50000.00");

    @Override
    public BigDecimal calculateFee(TicketTier tier, int quantity, PricingStrategy strategy) {
        if (quantity > maxTeamSize) {
            throw new IllegalArgumentException("Hackathon team registrations allow at most " + maxTeamSize + " members");
        }
        BigDecimal unit = strategy.calculateUnitPrice(this, tier);
        BigDecimal total = unit.multiply(BigDecimal.valueOf(quantity));
        if (quantity >= minTeamSize) {
            total = total.multiply(new BigDecimal("0.85")).setScale(2, RoundingMode.HALF_UP);
        }
        return total.setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public String getEventRules() {
        return "Hackathon Theme: " + theme + " | Team size " + minTeamSize + "-" + maxTeamSize
                + " | Prize Pool ₹" + prizePool + " | 15% team discount (" + minTeamSize + "+)";
    }

    @Override
    public String getEventKind() {
        return "HACKATHON";
    }

    public String getTheme() { return theme; }
    public void setTheme(String theme) { this.theme = theme; }

    public int getMinTeamSize() { return minTeamSize; }
    public void setMinTeamSize(int minTeamSize) { this.minTeamSize = minTeamSize; }

    public int getMaxTeamSize() { return maxTeamSize; }
    public void setMaxTeamSize(int maxTeamSize) { this.maxTeamSize = maxTeamSize; }

    public BigDecimal getPrizePool() { return prizePool; }
    public void setPrizePool(BigDecimal prizePool) { this.prizePool = prizePool; }
}
