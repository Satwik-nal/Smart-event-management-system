package com.sems.config;

import com.sems.entity.*;
import com.sems.entity.enums.PaymentMethod;
import com.sems.entity.enums.PricingMode;
import com.sems.repository.*;
import com.sems.strategy.PaymentProcessorFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final String SEED_PLACEHOLDER_HASH =
            "$2a$10$7EqJtq98hPqEX7fNZaFWoOhi5E0X7rB5lQ8rV1jS6dI8sT0sR2l6a";

    private final UserRepository userRepository;
    private final VenueRepository venueRepository;
    private final EventRepository eventRepository;
    private final BookingRepository bookingRepository;
    private final FeedbackRepository feedbackRepository;
    private final PaymentProcessorFactory paymentFactory;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(
            UserRepository userRepository,
            VenueRepository venueRepository,
            EventRepository eventRepository,
            BookingRepository bookingRepository,
            FeedbackRepository feedbackRepository,
            PaymentProcessorFactory paymentFactory,
            PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.venueRepository = venueRepository;
        this.eventRepository = eventRepository;
        this.bookingRepository = bookingRepository;
        this.feedbackRepository = feedbackRepository;
        this.paymentFactory = paymentFactory;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        String encodedDemoPassword = passwordEncoder.encode("Password@123");

        if (userRepository.count() > 0) {
            userRepository.findAll().stream()
                    .filter(u -> SEED_PLACEHOLDER_HASH.equals(u.getPasswordHash()))
                    .forEach(u -> {
                        u.setPasswordHash(encodedDemoPassword);
                        userRepository.save(u);
                    });
            eventRepository.findAll().stream()
                    .filter(e -> LocalDate.of(2026, 12, 14).equals(e.getStartTime().toLocalDate()))
                    .forEach(e -> {
                        e.setStartTime(e.getStartTime().plusDays(9));
                        e.setEndTime(e.getEndTime().plusDays(9));
                        eventRepository.save(e);
                    });
            return;
        }

        userRepository.save(new Admin("Platform Admin", "admin@sems.io", encodedDemoPassword, "+91-9000000001"));
        Organizer organizer = userRepository.save(new Organizer(
                "Nova Events Hub", "organizer@sems.io", encodedDemoPassword, "+91-9000000002", "Nova Events Pvt Ltd"));
        Attendee alice = userRepository.save(new Attendee(
                "Alice Sharma", "alice@sems.io", encodedDemoPassword, "+91-9000000003", "[\"AI\",\"Java\",\"Workshop\",\"Architecture\"]"));
        userRepository.save(new Attendee(
                "Bob Verma", "bob@sems.io", encodedDemoPassword, "+91-9000000004", "[\"Music\",\"Cultural\",\"Hackathon\"]"));

        Venue v1 = venueRepository.save(new Venue("Grand Tech Convention Center", "100 Innovation Blvd", "Bengaluru", 1500));
        Venue v2 = venueRepository.save(new Venue("Skyline Auditorium", "42 Harbor Drive", "Mumbai", 800));
        Venue v3 = venueRepository.save(new Venue("Campus Innovation Hub", "12 University Rd", "Hyderabad", 400));

        Workshop workshop = new Workshop();
        workshop.setDeliveryMode("IN_PERSON");
        workshop.setTitle("Java 21 & Spring Boot OOP Masterclass");
        workshop.setDescription("Hands-on coding workshop covering OOP design patterns, REST APIs, and MySQL transactions.");
        workshop.setCategory("Technology");
        workshop.setTags("Java,Spring,OOP,Workshop");
        workshop.setStartTime(LocalDateTime.of(2026, 12, 23, 11, 14, 16));
        workshop.setEndTime(LocalDateTime.of(2026, 12, 23, 17, 14, 16));
        workshop.setPricingMode(PricingMode.DYNAMIC);
        workshop.setVenue(v1);
        workshop.setHallName("Lab Hall A");
        workshop.setOrganizer(organizer);
        workshop.setInstructorName("Dr. Vikram Mehta");
        workshop.setMaterialFee(new BigDecimal("75.00"));
        TicketTier wTier = new TicketTier("Hands-On Seat", new BigDecimal("799.00"), 50);
        workshop.addTicketTier(wTier);
        workshop.addTicketTier(new TicketTier("Audit Only", new BigDecimal("399.00"), 100));
        workshop = eventRepository.save(workshop);

        Hackathon hackathon = new Hackathon();
        hackathon.setDeliveryMode("IN_PERSON");
        hackathon.setTitle("Smart Campus AI Hackathon 2027");
        hackathon.setDescription("24-hour team hackathon building intelligent campus sustainability and event tools.");
        hackathon.setCategory("Innovation");
        hackathon.setTags("AI,Hackathon,Cloud,Java");
        hackathon.setStartTime(LocalDateTime.now().plusDays(10));
        hackathon.setEndTime(LocalDateTime.now().plusDays(11));
        hackathon.setPricingMode(PricingMode.DYNAMIC);
        hackathon.setVenue(v3);
        hackathon.setHallName("Main Arena");
        hackathon.setOrganizer(organizer);
        hackathon.setTheme("AI for Sustainable Cities");
        hackathon.setMinTeamSize(2);
        hackathon.setMaxTeamSize(4);
        hackathon.setPrizePool(new BigDecimal("100000.00"));
        TicketTier hTier = new TicketTier("Hacker Pass", new BigDecimal("499.00"), 20);
        hackathon.addTicketTier(hTier);
        eventRepository.save(hackathon);

        CulturalEvent cultural = new CulturalEvent();
        cultural.setDeliveryMode("IN_PERSON");
        cultural.setTitle("Indie Soundwave & Cultural Night");
        cultural.setDescription("Live indie bands, digital art showcases, and food stalls under the open sky.");
        cultural.setCategory("Cultural");
        cultural.setTags("Music,Cultural,Art,Fest");
        cultural.setStartTime(LocalDateTime.now().plusDays(16));
        cultural.setEndTime(LocalDateTime.now().plusDays(16).plusHours(5));
        cultural.setPricingMode(PricingMode.EARLY_BIRD);
        cultural.setVenue(v2);
        cultural.setHallName("Rooftop Amphitheater");
        cultural.setOrganizer(organizer);
        cultural.setHeadliner("The Midnight Echoes");
        cultural.addTicketTier(new TicketTier("VIP Lounge", new BigDecimal("1499.00"), 80));
        cultural.addTicketTier(new TicketTier("General Entry", new BigDecimal("599.00"), 300));
        eventRepository.save(cultural);

        // Seed one checked-in booking for Alice so Certificate PDF + Feedback + Analytics chart work immediately
        TicketTier savedWorkshopTier = workshop.getTicketTiers().get(0);
        savedWorkshopTier.register(1);
        Booking demoBooking = new Booking();
        demoBooking.setBookingReference("SEMS-DEMO2027");
        demoBooking.setAttendee(alice);
        demoBooking.setEvent(workshop);
        demoBooking.setTicketTier(savedWorkshopTier);
        demoBooking.setQuantity(1);
        demoBooking.setTotalAmount(new BigDecimal("874.00"));
        demoBooking.attachPayment(paymentFactory.getProcessor(PaymentMethod.UPI).process(new BigDecimal("874.00")));
        Ticket demoTicket = new Ticket("TKT-DEMO-ALICE-001");
        demoTicket.checkIn();
        demoBooking.addTicket(demoTicket);
        bookingRepository.save(demoBooking);

        feedbackRepository.save(new Feedback(workshop, alice, 5, "Awesome hands-on OOP walkthrough!"));
    }
}
