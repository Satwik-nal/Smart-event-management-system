package com.sems.service;

import com.sems.dto.BookingDTOs.*;
import com.sems.entity.*;
import com.sems.entity.enums.PaymentMethod;
import com.sems.entity.enums.TicketStatus;
import com.sems.entity.enums.WaitlistStatus;
import com.sems.exception.ResourceNotFoundException;
import com.sems.exception.UnauthorizedException;
import com.sems.repository.*;
import com.sems.strategy.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
public class BookingServiceImpl implements BookingService {

    private final BookingRepository bookingRepository;
    private final EventRepository eventRepository;
    private final TicketTierRepository tierRepository;
    private final UserRepository userRepository;
    private final TicketRepository ticketRepository;
    private final WaitlistRepository waitlistRepository;
    private final PricingStrategyFactory pricingFactory;
    private final PaymentProcessorFactory paymentFactory;
    private final List<NotificationService> notificationServices;
    private final QrCodeService qrCodeService;

    public BookingServiceImpl(
            BookingRepository bookingRepository,
            EventRepository eventRepository,
            TicketTierRepository tierRepository,
            UserRepository userRepository,
            TicketRepository ticketRepository,
            WaitlistRepository waitlistRepository,
            PricingStrategyFactory pricingFactory,
            PaymentProcessorFactory paymentFactory,
            List<NotificationService> notificationServices,
            QrCodeService qrCodeService) {
        this.bookingRepository = bookingRepository;
        this.eventRepository = eventRepository;
        this.tierRepository = tierRepository;
        this.userRepository = userRepository;
        this.ticketRepository = ticketRepository;
        this.waitlistRepository = waitlistRepository;
        this.pricingFactory = pricingFactory;
        this.paymentFactory = paymentFactory;
        this.notificationServices = notificationServices;
        this.qrCodeService = qrCodeService;
    }

    @Override
    @Transactional
    public BookingResponse createBooking(CreateBookingRequest req, String attendeeEmail) {
        User attendee = userRepository.findByEmail(attendeeEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Event event = eventRepository.findById(req.eventId())
                .orElseThrow(() -> new ResourceNotFoundException("Event not found"));
        // Acquire MySQL row-level pessimistic write lock (SELECT ... FOR UPDATE)
        TicketTier tier = tierRepository.findByIdForUpdate(req.tierId())
                .orElseThrow(() -> new ResourceNotFoundException("Ticket tier not found"));

        if (!tier.getEvent().getId().equals(event.getId())) {
            throw new IllegalArgumentException("Ticket tier does not belong to selected event");
        }

        // Polymorphic fee calculation via Event subclass + PricingStrategy
        PricingStrategy pricingStrategy = pricingFactory.getStrategy(event.getPricingMode());
        BigDecimal totalAmount = event.calculateFee(tier, req.quantity(), pricingStrategy);

        // Encapsulated seat mutation: only via register()
        tier.register(req.quantity());

        PaymentProcessor processor = paymentFactory.getProcessor(req.paymentMethod());
        Payment payment = processor.process(totalAmount);

        Booking booking = buildBooking(attendee, event, tier, req.quantity(), totalAmount, payment);
        Booking saved = bookingRepository.save(booking);

        dispatchNotifications(attendee,
                "Registration Confirmed: " + event.getTitle(),
                "Booking " + saved.getBookingReference() + " confirmed for " + req.quantity()
                        + " seat(s) in " + tier.getTierName() + ". QR pass ready!");

        return toResponse(saved);
    }

    @Override
    @Transactional
    public BookingResponse cancelBooking(Long bookingId, String attendeeEmail) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));

        if (!booking.getAttendee().getEmail().equals(attendeeEmail)) {
            throw new UnauthorizedException("You cannot cancel another user's booking");
        }

        booking.cancel();
        TicketTier tier = tierRepository.findByIdForUpdate(booking.getTicketTier().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Ticket tier not found"));
        // Encapsulated seat restoration: only via synchronized cancel()
        tier.cancel(booking.getQuantity());
        Booking savedCancelled = bookingRepository.save(booking);

        // Smart FIFO Waitlist Auto-Promotion: automatically registers the next waiting attendee
        promoteWaitlistIfPossible(tier);

        return toResponse(savedCancelled);
    }

    private void promoteWaitlistIfPossible(TicketTier tier) {
        List<WaitlistEntry> waiting = waitlistRepository
                .findByTicketTierIdAndStatusOrderByCreatedAtAsc(tier.getId(), WaitlistStatus.WAITING);
        for (WaitlistEntry entry : waiting) {
            if (tier.getAvailableSeats() >= entry.getRequestedQuantity()) {
                Event event = tier.getEvent();
                PricingStrategy strategy = pricingFactory.getStrategy(event.getPricingMode());
                BigDecimal amount = event.calculateFee(tier, entry.getRequestedQuantity(), strategy);

                tier.register(entry.getRequestedQuantity());
                Payment payment = paymentFactory.getProcessor(PaymentMethod.UPI).process(amount);
                Booking promotedBooking = buildBooking(
                        entry.getAttendee(), event, tier, entry.getRequestedQuantity(), amount, payment);
                bookingRepository.save(promotedBooking);

                entry.promote();
                waitlistRepository.save(entry);

                dispatchNotifications(entry.getAttendee(),
                        "Waitlist Auto-Promoted: " + event.getTitle(),
                        "A seat opened up! You have been automatically registered ("
                                + promotedBooking.getBookingReference() + ") and your QR pass is ready.");
                break;
            }
        }
    }

    private Booking buildBooking(
            User attendee,
            Event event,
            TicketTier tier,
            int quantity,
            BigDecimal totalAmount,
            Payment payment) {
        Booking booking = new Booking();
        booking.setBookingReference("SEMS-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        booking.setAttendee(attendee);
        booking.setEvent(event);
        booking.setTicketTier(tier);
        booking.setQuantity(quantity);
        booking.setTotalAmount(totalAmount);
        booking.attachPayment(payment);

        for (int i = 0; i < quantity; i++) {
            booking.addTicket(new Ticket("TKT-" + UUID.randomUUID().toString().toUpperCase()));
        }
        return booking;
    }

    private void dispatchNotifications(User user, String subject, String message) {
        for (NotificationService service : notificationServices) {
            String recipient = "SMS".equals(service.getChannel()) && user.getPhone() != null
                    ? user.getPhone()
                    : user.getEmail();
            service.send(recipient, subject, message);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<BookingResponse> getMyBookings(String attendeeEmail) {
        User attendee = userRepository.findByEmail(attendeeEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return bookingRepository.findByAttendeeIdOrderByCreatedAtDesc(attendee.getId()).stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public void joinWaitlist(WaitlistRequest req, String attendeeEmail) {
        User attendee = userRepository.findByEmail(attendeeEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Event event = eventRepository.findById(req.eventId())
                .orElseThrow(() -> new ResourceNotFoundException("Event not found"));
        // Acquire MySQL row-level pessimistic write lock (SELECT ... FOR UPDATE)
        TicketTier tier = tierRepository.findByIdForUpdate(req.tierId())
                .orElseThrow(() -> new ResourceNotFoundException("Ticket tier not found"));

        WaitlistEntry entry = new WaitlistEntry();
        entry.setAttendee(attendee);
        entry.setEvent(event);
        entry.setTicketTier(tier);
        entry.setRequestedQuantity(req.requestedQuantity());
        waitlistRepository.save(entry);
    }

    @Override
    @Transactional(readOnly = true)
    public List<WaitlistResponse> getMyWaitlist(String attendeeEmail) {
        User attendee = userRepository.findByEmail(attendeeEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return waitlistRepository.findByAttendeeIdOrderByCreatedAtDesc(attendee.getId()).stream()
                .map(w -> new WaitlistResponse(
                        w.getId(),
                        w.getEvent().getId(),
                        w.getEvent().getTitle(),
                        w.getTicketTier().getTierName(),
                        w.getRequestedQuantity(),
                        w.getStatus(),
                        w.getCreatedAt()
                ))
                .toList();
    }

    @Override
    @Transactional
    public CheckInResponse verifyAndCheckIn(String qrToken) {
        Ticket ticket = ticketRepository.findByQrToken(qrToken)
                .orElseThrow(() -> new ResourceNotFoundException("Invalid QR ticket token: " + qrToken));

        Booking booking = ticket.getBooking();
        if (ticket.getStatus() == TicketStatus.CHECKED_IN) {
            return new CheckInResponse(false, "Already checked in",
                    booking.getEvent().getTitle(),
                    booking.getAttendee().getFullName(),
                    booking.getTicketTier().getTierName(),
                    ticket.getCheckedInAt());
        }

        ticket.checkIn();
        ticketRepository.save(ticket);

        return new CheckInResponse(true, "Check-in successful",
                booking.getEvent().getTitle(),
                booking.getAttendee().getFullName(),
                booking.getTicketTier().getTierName(),
                ticket.getCheckedInAt());
    }

    private BookingResponse toResponse(Booking booking) {
        List<TicketPassResponse> ticketPasses = booking.getTickets().stream()
                .map(t -> new TicketPassResponse(
                        t.getId(),
                        t.getQrToken(),
                        qrCodeService.generateBase64Qr(t.getQrToken()),
                        t.getStatus(),
                        t.getCheckedInAt()
                ))
                .toList();

        boolean attended = booking.getTickets().stream()
                .anyMatch(t -> t.getStatus() == TicketStatus.CHECKED_IN);

        return new BookingResponse(
                booking.getId(),
                booking.getBookingReference(),
                booking.getEvent().getId(),
                booking.getEvent().getEventKind(),
                booking.getEvent().getTitle(),
                booking.getEvent().getLocationSummary(),
                booking.getEvent().getStartTime(),
                booking.getTicketTier().getTierName(),
                booking.getQuantity(),
                booking.getTotalAmount(),
                booking.getStatus(),
                booking.getPayment() != null ? booking.getPayment().getTransactionReference() : null,
                attended,
                ticketPasses
        );
    }
}
