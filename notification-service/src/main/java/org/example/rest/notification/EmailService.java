package org.example.rest.notification;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import org.example.rest.messaging.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/**
 * Sends HTML emails for booking lifecycle events.
 * Methods accept message DTOs — no dependency on other services' domain objects.
 * If JavaMailSender is not configured, falls back to logging.
 */
@Service
@RequiredArgsConstructor
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username:noreply@waddler.com}")
    private String senderAddress;

    // -----------------------------------------------------------------------
    // Core send
    // -----------------------------------------------------------------------

    public void sendEmail(EmailDetails details) {
        try {
            MimeMessage msg = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(msg, true, "UTF-8");
            helper.setFrom(senderAddress);
            helper.setTo(details.getRecipient());
            helper.setSubject(details.getSubject());
            helper.setText(HTML_HEADER + details.getMessageBody() + HTML_FOOTER, true);
            mailSender.send(msg);
            log.info("Email sent to={} subject={}", details.getRecipient(), details.getSubject());
        } catch (Exception e) {
            log.warn("Email send failed (to={} subject={}): {} — notification still recorded",
                    details.getRecipient(), details.getSubject(), e.getMessage());
        }
    }

    // -----------------------------------------------------------------------
    // Booking emails (accept message DTOs, not domain entities)
    // -----------------------------------------------------------------------

    public void sendBookingCreated(BookingCreatedMessage msg) {
        String nights = nightsLabel(msg.getCheckInDate(), msg.getCheckOutDate());
        String body = """
                <h2 class="greeting">Booking received!</h2>
                <p class="text">Hello <strong>%s</strong>, we've received your booking request. The hotel will review and confirm it shortly.</p>
                <div class="nights-banner">%s &nbsp;·&nbsp; %s</div>
                <table class="info">
                  <tr><td>Booking ID</td><td><strong>#%d</strong></td></tr>
                  <tr><td>Hotel</td><td>%s</td></tr>
                  <tr><td>Check-in</td><td>%s</td></tr>
                  <tr><td>Check-out</td><td>%s</td></tr>
                  <tr><td>Guests</td><td>%d</td></tr>
                  <tr><td>Total</td><td><strong>$%.2f</strong></td></tr>
                  <tr><td>Status</td><td><span class="badge badge-pending">Pending confirmation</span></td></tr>
                </table>
                <p class="text">You'll receive another email once the hotel confirms your booking. Stay tuned!</p>
                """.formatted(
                name(msg.getRecipientName()), nights, msg.getHotelName(),
                msg.getBookingId(), msg.getHotelName(),
                str(msg.getCheckInDate()), str(msg.getCheckOutDate()),
                msg.getNumberOfGuests(), msg.getTotalPrice());

        log.info("[NOTIFICATION] BOOKING_CREATED bookingId={} recipient={}", msg.getBookingId(), msg.getUserEmail());
        if (hasEmail(msg.getUserEmail())) {
            sendEmail(EmailMessageBuilder.builder()
                    .to(msg.getUserEmail())
                    .subject("Waddler — Booking #" + msg.getBookingId() + " Received")
                    .body(body)
                    .build());
        }
    }

    public void sendBookingConfirmed(BookingConfirmedMessage msg) {
        String nights = nightsLabel(msg.getCheckInDate(), msg.getCheckOutDate());
        String body = """
                <h2 class="greeting">Booking confirmed!</h2>
                <p class="text">Hello <strong>%s</strong>, great news — your booking has been confirmed. We look forward to welcoming you!</p>
                <div class="nights-banner">%s &nbsp;·&nbsp; %s</div>
                <table class="info">
                  <tr><td>Booking ID</td><td><strong>#%d</strong></td></tr>
                  <tr><td>Hotel</td><td>%s</td></tr>
                  <tr><td>Check-in</td><td>%s</td></tr>
                  <tr><td>Check-out</td><td>%s</td></tr>
                  <tr><td>Guests</td><td>%d</td></tr>
                  <tr><td>Total</td><td><strong>$%.2f</strong></td></tr>
                  <tr><td>Status</td><td><span class="badge badge-success">Confirmed</span></td></tr>
                </table>
                <div class="box box-purple">Your loyalty account has been credited with <strong>20 points</strong> for this booking.</div>
                """.formatted(
                name(msg.getRecipientName()), nights, msg.getHotelName(),
                msg.getBookingId(), msg.getHotelName(),
                str(msg.getCheckInDate()), str(msg.getCheckOutDate()),
                msg.getNumberOfGuests(), msg.getTotalPrice());

        log.info("[NOTIFICATION] BOOKING_CONFIRMED bookingId={} recipient={}", msg.getBookingId(), msg.getUserEmail());
        if (hasEmail(msg.getUserEmail())) {
            sendEmail(EmailMessageBuilder.builder()
                    .to(msg.getUserEmail())
                    .subject("Waddler — Booking #" + msg.getBookingId() + " Confirmed!")
                    .body(body)
                    .build());
        }
    }

    public void sendBookingCancelled(BookingCancelledMessage msg) {
        BigDecimal refund = msg.getRefundAmount() != null ? msg.getRefundAmount() : BigDecimal.ZERO;
        String refundLine = refund.compareTo(BigDecimal.ZERO) > 0
                ? "<div class=\"box box-success\">A refund of <strong>$" + refund.toPlainString()
                  + "</strong> will be processed within 5–7 business days.</div>"
                : "<div class=\"box box-warning\">No refund applies for this cancellation.</div>";

        String body = """
                <h2 class="greeting">Booking cancelled</h2>
                <p class="text">Hello <strong>%s</strong>, your booking has been cancelled.</p>
                <table class="info">
                  <tr><td>Booking ID</td><td><strong>#%d</strong></td></tr>
                  <tr><td>Hotel</td><td>%s</td></tr>
                  <tr><td>Check-in</td><td>%s</td></tr>
                  <tr><td>Check-out</td><td>%s</td></tr>
                  <tr><td>Status</td><td><span class="badge badge-danger">Cancelled</span></td></tr>
                </table>
                %s
                """.formatted(
                name(msg.getRecipientName()), msg.getBookingId(), msg.getHotelName(),
                str(msg.getCheckInDate()), str(msg.getCheckOutDate()), refundLine);

        log.info("[NOTIFICATION] BOOKING_CANCELLED bookingId={} refund={} recipient={}", msg.getBookingId(), refund, msg.getUserEmail());
        if (hasEmail(msg.getUserEmail())) {
            sendEmail(EmailMessageBuilder.builder()
                    .to(msg.getUserEmail())
                    .subject("Waddler — Booking #" + msg.getBookingId() + " Cancelled")
                    .body(body)
                    .build());
        }
    }

    public void sendCancellationDenied(BookingCancellationDeniedMessage msg) {
        int required = msg.getRequiredDaysNotice() != null ? msg.getRequiredDaysNotice() : 0;
        String body = """
                <h2 class="greeting">Cancellation request denied</h2>
                <p class="text">Hello <strong>%s</strong>, your cancellation request could not be processed because it violates the cancellation policy.</p>
                <div class="box box-danger">The policy requires cancellation at least <strong>%d days</strong> before check-in. Your check-in is in <strong>%d days</strong>.</div>
                <table class="info">
                  <tr><td>Hotel</td><td>%s</td></tr>
                  <tr><td>Check-in</td><td>%s</td></tr>
                  <tr><td>Days until check-in</td><td>%d days</td></tr>
                  <tr><td>Required notice</td><td>%d days</td></tr>
                </table>
                <p class="text">If you have any questions, please contact our support team.</p>
                """.formatted(
                name(msg.getRecipientName()), required, msg.getDaysUntilCheckIn(),
                msg.getHotelName(), str(msg.getCheckInDate()),
                msg.getDaysUntilCheckIn(), required);

        log.info("[NOTIFICATION] BOOKING_CANCELLATION_DENIED bookingId={} daysUntilCheckIn={} recipient={}",
                msg.getBookingId(), msg.getDaysUntilCheckIn(), msg.getUserEmail());
        if (hasEmail(msg.getUserEmail())) {
            sendEmail(EmailMessageBuilder.builder()
                    .to(msg.getUserEmail())
                    .subject("Waddler — Cancellation Request Denied for Booking #" + msg.getBookingId())
                    .body(body)
                    .build());
        }
    }

    // -----------------------------------------------------------------------
    // Helpers
    // -----------------------------------------------------------------------

    private boolean hasEmail(String email) {
        return email != null && !email.isBlank();
    }

    private String name(String n) {
        return (n != null && !n.isBlank()) ? n : "Guest";
    }

    private String str(Object o) {
        return o != null ? o.toString() : "N/A";
    }

    private String nightsLabel(java.time.LocalDate checkIn, java.time.LocalDate checkOut) {
        if (checkIn == null || checkOut == null) return "N/A";
        long nights = java.time.temporal.ChronoUnit.DAYS.between(checkIn, checkOut);
        return nights + (nights == 1 ? " night" : " nights");
    }

    // -----------------------------------------------------------------------
    // Shared HTML templates
    // -----------------------------------------------------------------------

    private static final String HTML_HEADER = """
            <html><head><meta charset="UTF-8"/>
            <style>
              *{margin:0;padding:0;box-sizing:border-box}
              body{background:#f5f3ff;font-family:-apple-system,BlinkMacSystemFont,'Segoe UI',Roboto,sans-serif}
              .wrapper{background:#f5f3ff;padding:32px 16px}
              .container{background:#fff;max-width:580px;margin:0 auto;border-radius:16px;overflow:hidden;border:1px solid #e8e4f8}
              .header{background:#534AB7;padding:18px 28px}
              .header-name{font-size:22px;font-weight:600;color:#EEEDFE}
              .body{padding:32px 28px}
              .greeting{font-size:22px;font-weight:600;color:#1a1a2e;margin-bottom:8px}
              .text{font-size:14px;color:#555;line-height:1.7;margin-bottom:16px}
              .nights-banner{background:#534AB7;color:#EEEDFE;border-radius:10px;padding:14px 20px;margin:16px 0;text-align:center;font-size:16px;font-weight:600}
              table.info{width:100%;border-collapse:collapse;margin:16px 0;font-size:13px}
              table.info tr:nth-child(odd) td{background:#f5f3ff}
              table.info td{padding:10px 12px;border-bottom:1px solid #ede9fb;color:#1a1a2e}
              table.info td:first-child{color:#777;width:44%}
              .badge{display:inline-block;padding:3px 12px;border-radius:20px;font-size:12px;font-weight:500}
              .badge-pending{background:#fff8e1;color:#b45309}
              .badge-success{background:#ecfdf5;color:#065f46}
              .badge-danger{background:#fef2f2;color:#991b1b}
              .box{border-radius:10px;padding:14px 16px;margin:16px 0;font-size:13px;line-height:1.6}
              .box-purple{background:#eeedfe;border-left:3px solid #534AB7;color:#3c3489}
              .box-warning{background:#fffbeb;border-left:3px solid #f59e0b;color:#78350f}
              .box-danger{background:#fef2f2;border-left:3px solid #ef4444;color:#7f1d1d}
              .box-success{background:#ecfdf5;border-left:3px solid #10b981;color:#064e3b}
              .divider{border:none;border-top:1px solid #ede9fb;margin:24px 0}
              .sign-off{font-size:14px;color:#555;line-height:1.7}
              .footer{background:#f5f3ff;padding:16px 28px;text-align:center;font-size:12px;color:#999;border-top:1px solid #ede9fb}
            </style></head><body>
            <div class="wrapper"><div class="container">
              <div class="header"><span class="header-name">Waddler</span></div>
              <div class="body">
            """;

    private static final String HTML_FOOTER = """
              <hr class="divider"/>
              <p class="sign-off">Safe travels,<br/><strong>The Waddler Team</strong></p>
              </div>
              <div class="footer">&copy; 2026 Waddler &nbsp;&middot;&nbsp;
                <a href="mailto:waddler.info@gmail.com" style="color:#534AB7;text-decoration:none;">waddler.info@gmail.com</a>
              </div>
            </div></div></body></html>
            """;
}
