package com.sems.dto;

import com.sems.entity.enums.PricingMode;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public final class EventDTOs {
    private EventDTOs() {}

    public record TicketTierInput(
            @NotBlank String tierName,
            @NotNull @DecimalMin("0.0") BigDecimal basePrice,
            @Min(1) int totalSeats
    ) {}

    public record CreateEventRequest(
            @NotBlank String eventKind,    // WORKSHOP, HACKATHON, CULTURAL
            @NotBlank String deliveryMode, // IN_PERSON, VIRTUAL
            @NotBlank String title,
            @NotBlank String description,
            @NotBlank String category,
            String tags,
            @NotNull LocalDateTime startTime,
            @NotNull LocalDateTime endTime,
            @NotNull PricingMode pricingMode,
            // In-person venue fields (checked for hall clash)
            Long venueId,
            String hallName,
            // Virtual fields
            String platform,
            String streamUrl,
            // Polymorphic subtype fields
            String instructorName,
            BigDecimal materialFee,
            String theme,
            Integer minTeamSize,
            Integer maxTeamSize,
            BigDecimal prizePool,
            String headliner,
            String ageRestriction,
            @NotEmpty @Valid List<TicketTierInput> tiers
    ) {}

    public record TicketTierResponse(
            Long id,
            String tierName,
            BigDecimal basePrice,
            BigDecimal currentDynamicPrice,
            String pricingLabel,
            int totalSeats,
            int availableSeats,
            double occupancyPercent
    ) {}

    public record EventResponse(
            Long id,
            String eventKind,
            String deliveryMode,
            String title,
            String description,
            String category,
            String tags,
            LocalDateTime startTime,
            LocalDateTime endTime,
            String status,
            PricingMode pricingMode,
            Long venueId,
            String hallName,
            String locationSummary,
            String eventRules,
            String organizerName,
            boolean reminderSent,
            double averageRating,
            int feedbackCount,
            List<TicketTierResponse> tiers
    ) {}
}
