package com.sems.service;

import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfWriter;
import com.sems.entity.Booking;
import com.sems.entity.enums.TicketStatus;
import com.sems.exception.ResourceNotFoundException;
import com.sems.exception.UnauthorizedException;
import com.sems.repository.BookingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.time.format.DateTimeFormatter;

/**
 * Generates an official PDF Certificate of Attendance for attendees who checked in.
 */
@Service
public class CertificateService {

    private final BookingRepository bookingRepository;

    public CertificateService(BookingRepository bookingRepository) {
        this.bookingRepository = bookingRepository;
    }

    @Transactional(readOnly = true)
    public byte[] generateCertificatePdf(Long bookingId, String requesterEmail) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));

        if (!booking.getAttendee().getEmail().equals(requesterEmail)) {
            throw new UnauthorizedException("You can only download certificates for your own registrations");
        }

        boolean attended = booking.getTickets().stream()
                .anyMatch(t -> t.getStatus() == TicketStatus.CHECKED_IN);
        if (!attended) {
            throw new IllegalStateException("Certificate is available only after QR check-in at the event");
        }

        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document doc = new Document(PageSize.A4.rotate(), 50, 50, 50, 50);
            PdfWriter.getInstance(doc, out);
            doc.open();

            Font brandFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14, new Color(79, 70, 229)); // #4F46E5
            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 32, new Color(17, 24, 39)); // #111827
            Font subFont = FontFactory.getFont(FontFactory.HELVETICA, 14, new Color(75, 85, 99));
            Font nameFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 26, new Color(245, 158, 11)); // #F59E0B
            Font eventFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, new Color(79, 70, 229));
            Font metaFont = FontFactory.getFont(FontFactory.HELVETICA, 11, new Color(107, 114, 128));

            Paragraph header = new Paragraph("SMART EVENT MANAGEMENT SYSTEM (SEMS)", brandFont);
            header.setAlignment(Element.ALIGN_CENTER);
            doc.add(header);

            Paragraph title = new Paragraph("\nCERTIFICATE OF ATTENDANCE", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            doc.add(title);

            Paragraph presented = new Paragraph("\nThis is proudly presented to", subFont);
            presented.setAlignment(Element.ALIGN_CENTER);
            doc.add(presented);

            Paragraph attendee = new Paragraph("\n" + booking.getAttendee().getFullName(), nameFont);
            attendee.setAlignment(Element.ALIGN_CENTER);
            doc.add(attendee);

            Paragraph forText = new Paragraph("\nfor actively attending the " + booking.getEvent().getEventKind().toLowerCase() + " event", subFont);
            forText.setAlignment(Element.ALIGN_CENTER);
            doc.add(forText);

            Paragraph eventTitle = new Paragraph("\n" + booking.getEvent().getTitle(), eventFont);
            eventTitle.setAlignment(Element.ALIGN_CENTER);
            doc.add(eventTitle);

            String dateStr = booking.getEvent().getStartTime().format(DateTimeFormatter.ofPattern("dd MMM yyyy"));
            Paragraph details = new Paragraph(
                    "\nHeld on " + dateStr + " • " + booking.getEvent().getLocationSummary()
                            + "\nOrganized by " + booking.getEvent().getOrganizer().getOrganizationName()
                            + " • Booking Ref: " + booking.getBookingReference(),
                    metaFont);
            details.setAlignment(Element.ALIGN_CENTER);
            doc.add(details);

            doc.close();
            return out.toByteArray();
        } catch (Exception e) {
            throw new IllegalStateException("Failed to generate PDF certificate", e);
        }
    }
}
