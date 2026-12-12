package com.sems.dto;

import com.sems.entity.enums.BookingStatus;
import com.sems.entity.enums.PaymentMethod;
import com.sems.entity.enums.Role;
import com.sems.entity.enums.TicketStatus;
import com.sems.entity.enums.WaitlistStatus;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public final class BookingDTOs {
    private BookingDTOs() {}

    public record CreateBookingRequest(
            @NotNull Long eventId,
            @NotNull Long tierId,
            @Min(1) int quantity,
            @NotNull PaymentMethod paymentMethod
    ) {}

    public record WaitlistRequest(
            @NotNull Long eventId,
            @NotNull Long tierId,
            @Min(1) int requestedQuantity
    ) {}

    public record WaitlistResponse(
            Long id,
            Long eventId,
            String eventTitle,
            String tierName,
            int requestedQuantity,
            WaitlistStatus status,
            LocalDateTime createdAt
    ) {}

    public record TicketPassResponse(
            Long id,
            String qrToken,
            String qrCodeBase64,
            TicketStatus status,
            LocalDateTime checkedInAt
    ) {}

    public record BookingResponse(
            Long id,
            String bookingReference,
            Long eventId,
            String eventKind,
            String eventTitle,
            String locationSummary,
            LocalDateTime eventStartTime,
            String tierName,
            int quantity,
            BigDecimal totalAmount,
            BookingStatus status,
            String transactionReference,
            boolean canDownloadCertificate,
            List<TicketPassResponse> tickets
    ) {}

    public record CheckInRequest(@NotBlank String qrToken) {}

    public record CheckInResponse(
            boolean valid,
            String message,
            String eventTitle,
            String attendeeName,
            String tierName,
            LocalDateTime checkedInAt
    ) {}

    public record FeedbackRequest(
            @NotNull Long eventId,
            @Min(1) @Max(5) int rating,
            String comment
    ) {}

    public record FeedbackResponse(
            Long id,
            Long eventId,
            String attendeeName,
            int rating,
            String comment,
            LocalDateTime createdAt
    ) {}

    public record EventMetric(
            Long eventId,
            String eventKind,
            String title,
            int totalCapacity,
            int registrations,
            int attendance,
            double occupancyPercent,
            double averageRating,
            BigDecimal revenue
    ) {}

    public record OrganizerAnalyticsResponse(
            int totalEvents,
            int totalRegistrations,
            int totalAttendance,
            double overallAverageRating,
            BigDecimal totalRevenue,
            List<EventMetric> eventBreakdown
    ) {}

    public record CreateVenueRequest(
            @NotBlank String name,
            @NotBlank String address,
            @NotBlank String city,
            @Min(1) int maxCapacity
    ) {}

    public record UserSummary(
            Long id,
            String fullName,
            String email,
            String phone,
            Role role,
            String organizationName
    ) {}

    public record NotificationLogResponse(
            Long id,
            String channel,
            String recipient,
            String subject,
            String message,
            LocalDateTime sentAt
    ) {}

    public record AdminOverviewResponse(
            long totalUsers,
            long totalEvents,
            long totalVenues,
            long totalBookings,
            long totalCheckedIn,
            BigDecimal totalPlatformRevenue,
            List<EventMetric> topEvents
    ) {}
}
