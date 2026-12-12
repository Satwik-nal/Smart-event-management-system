package com.sems.entity;

import com.sems.strategy.PricingStrategy;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * OOP Polymorphism: Workshop adds lab material kit fee, grants 10% discount on 3+ seats,
 * and caps single transactions to maxSeatsPerTx.
 */
@Entity
@Table(name = "workshop_events")
@DiscriminatorValue("WORKSHOP")
public class Workshop extends Event {

    @Column(name = "instructor_name", nullable = false, length = 120)
    private String instructorName = "Guest Mentor";

    @Column(name = "material_fee", nullable = false, precision = 10, scale = 2)
    private BigDecimal materialFee = new BigDecimal("50.00");

    @Column(name = "max_seats_per_tx", nullable = false)
    private int maxSeatsPerTx = 5;

    @Override
    public BigDecimal calculateFee(TicketTier tier, int quantity, PricingStrategy strategy) {
        if (quantity > maxSeatsPerTx) {
            throw new IllegalArgumentException("Workshop registrations are limited to " + maxSeatsPerTx + " seats per booking");
        }
        BigDecimal unit = strategy.calculateUnitPrice(this, tier);
        BigDecimal subtotal = unit.add(materialFee).multiply(BigDecimal.valueOf(quantity));
        if (quantity >= 3) {
            subtotal = subtotal.multiply(new BigDecimal("0.90")).setScale(2, RoundingMode.HALF_UP);
        }
        return subtotal.setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public String getEventRules() {
        return "Workshop by " + instructorName + " | Includes ₹" + materialFee
                + " lab kit/seat | Max " + maxSeatsPerTx + " seats/booking | 10% group discount (3+)";
    }

    @Override
    public String getEventKind() {
        return "WORKSHOP";
    }

    public String getInstructorName() { return instructorName; }
    public void setInstructorName(String instructorName) { this.instructorName = instructorName; }

    public BigDecimal getMaterialFee() { return materialFee; }
    public void setMaterialFee(BigDecimal materialFee) { this.materialFee = materialFee; }

    public int getMaxSeatsPerTx() { return maxSeatsPerTx; }
    public void setMaxSeatsPerTx(int maxSeatsPerTx) { this.maxSeatsPerTx = maxSeatsPerTx; }
}
