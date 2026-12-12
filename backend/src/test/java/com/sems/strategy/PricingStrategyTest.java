package com.sems.strategy;

import com.sems.entity.CulturalEvent;
import com.sems.entity.Hackathon;
import com.sems.entity.TicketTier;
import com.sems.entity.Workshop;
import com.sems.exception.SeatUnavailableException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class PricingStrategyTest {

    @Test
    void workshopHackathonAndCulturalCalculateFeesPolymorphically() {
        TicketTier tier = new TicketTier("Standard", new BigDecimal("1000.00"), 100);
        PricingStrategy standard = new StandardPricingStrategy();

        Workshop workshop = new Workshop();
        workshop.setStartTime(LocalDateTime.now().plusDays(10));
        workshop.setMaterialFee(new BigDecimal("50.00"));
        // 2 * (1000 + 50) = 2100.00
        assertEquals(new BigDecimal("2100.00"), workshop.calculateFee(tier, 2, standard));

        Hackathon hackathon = new Hackathon();
        hackathon.setStartTime(LocalDateTime.now().plusDays(10));
        // 2 * 1000 with 15% team discount = 1700.00
        assertEquals(new BigDecimal("1700.00"), hackathon.calculateFee(tier, 2, standard));

        CulturalEvent cultural = new CulturalEvent();
        cultural.setStartTime(LocalDateTime.now().plusDays(10));
        // 4 * 1000 with 10% squad discount = 3600.00
        assertEquals(new BigDecimal("3600.00"), cultural.calculateFee(tier, 4, standard));
    }

    @Test
    void dynamicDemandPricingAppliesSurgeAbove80PercentOccupancy() {
        Workshop event = new Workshop();
        event.setStartTime(LocalDateTime.now().plusDays(10));

        TicketTier tier = new TicketTier("VIP", new BigDecimal("1000.00"), 100);
        tier.register(85); // 85% sold

        DynamicDemandPricingStrategy strategy = new DynamicDemandPricingStrategy();
        BigDecimal price = strategy.calculateUnitPrice(event, tier);

        assertEquals(new BigDecimal("1250.00"), price);
    }

    @Test
    void ticketTierEncapsulationChangesSeatsOnlyViaRegisterAndCancel() {
        TicketTier tier = new TicketTier("General", new BigDecimal("500.00"), 5);
        tier.register(3);
        assertEquals(2, tier.getAvailableSeats());

        tier.cancel(2);
        assertEquals(4, tier.getAvailableSeats());

        assertThrows(SeatUnavailableException.class, () -> tier.register(5));
    }
}
