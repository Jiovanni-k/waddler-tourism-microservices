package org.example.rest.notification;

import jakarta.activation.DataHandler;
import jakarta.activation.FileDataSource;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeBodyPart;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.internet.MimeMultipart;
import lombok.RequiredArgsConstructor;
import org.example.rest.messaging.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

/**
 * Sends branded HTML emails for booking lifecycle events.
 * Accepts message DTOs (not monolith domain objects) — the notification-service
 * owns no other service's entity graph.
 * If the logo resource is missing or SMTP is not configured, the method logs
 * a warning and continues — the Notification record is always persisted.
 */
@Service
@RequiredArgsConstructor
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);

    private final JavaMailSender javaMailSender;

    @Value("${spring.mail.username}")
    private String emailSender;

    // -----------------------------------------------------------------------
    // HTML shell (same template as monolith, with logo cid embed)
    // -----------------------------------------------------------------------

    private final String emailHeader = """
            <html>
            <head>
              <meta charset="UTF-8"/>
              <meta name="viewport" content="width=device-width, initial-scale=1.0"/>
              <style>
                * { margin:0; padding:0; box-sizing:border-box; }
                body { background:#f5f3ff; font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif; }
                .wrapper { background:#f5f3ff; padding:32px 16px; }
                .container { background:#ffffff; max-width:580px; margin:0 auto; border-radius:16px; overflow:hidden; border:1px solid #e8e4f8; }
                .header { background:#534AB7; padding:18px 28px; display:flex; align-items:center; gap:12px; }
                .header img { height:42px; width:42px; border-radius:10px; object-fit:contain; }
                .header-name { font-size:22px; font-weight:600; color:#EEEDFE; letter-spacing:-0.3px; }
                .body { padding:32px 28px; }
                .greeting { font-size:22px; font-weight:600; color:#1a1a2e; margin-bottom:8px; }
                .text { font-size:14px; color:#555; line-height:1.7; margin-bottom:16px; }
                .nights-banner { background:#534AB7; color:#EEEDFE; border-radius:10px; padding:14px 20px; margin:16px 0; text-align:center; font-size:16px; font-weight:600; }
                table.info { width:100%; border-collapse:collapse; margin:16px 0; font-size:13px; }
                table.info tr:nth-child(odd) td { background:#f5f3ff; }
                table.info td { padding:10px 12px; border-bottom:1px solid #ede9fb; color:#1a1a2e; }
                table.info td:first-child { color:#777; width:44%; }
                .badge { display:inline-block; padding:3px 12px; border-radius:20px; font-size:12px; font-weight:500; }
                .badge-pending  { background:#fff8e1; color:#b45309; }
                .badge-success  { background:#ecfdf5; color:#065f46; }
                .badge-danger   { background:#fef2f2; color:#991b1b; }
                .badge-info     { background:#eeedfe; color:#3c3489; }
                .box { border-radius:10px; padding:14px 16px; margin:16px 0; font-size:13px; line-height:1.6; }
                .box-purple  { background:#eeedfe; border-left:3px solid #534AB7; color:#3c3489; }
                .box-warning { background:#fffbeb; border-left:3px solid #f59e0b; color:#78350f; }
                .box-danger  { background:#fef2f2; border-left:3px solid #ef4444; color:#7f1d1d; }
                .box-success { background:#ecfdf5; border-left:3px solid #10b981; color:#064e3b; }
                .big-number { text-align:center; padding:20px; background:#ecfdf5; border-radius:12px; margin:16px 0; }
                .big-number .amount { font-size:32px; font-weight:700; color:#065f46; }
                .big-number .label  { font-size:12px; color:#6ee7b7; margin-top:4px; }
                .divider { border:none; border-top:1px solid #ede9fb; margin:24px 0; }
                .sign-off { font-size:14px; color:#555; line-height:1.7; }
                .footer { background:#f5f3ff; padding:16px 28px; text-align:center; font-size:12px; color:#999; border-top:1px solid #ede9fb; }
                ul.steps { padding-left:20px; color:#555; font-size:14px; line-height:2; margin:12px 0 16px; }
              </style>
            </head>
            <body>
              <div class="wrapper">
                <div class="container">
                  <div class="header">
                    <img src="cid:logo" alt="Waddler"/>
                    <span class="header-name">Waddler</span>
                  </div>
                  <div class="body">
            """;

    private final String emailFooter = """
                    <hr class="divider"/>
                    <p class="sign-off">Safe travels,<br/><strong>The Waddler Team</strong></p>
                  </div>
                  <div class="footer">
                    &copy; 2026 Waddler &nbsp;&middot;&nbsp;
                    <a href="mailto:waddler.info@gmail.com" style="color:#534AB7;text-decoration:none;">waddler.info@gmail.com</a>
                  </div>
                </div>
              </div>
            </body>
            </html>
            """;

    // -----------------------------------------------------------------------
    // Core send — assembles multipart with optional logo
    // -----------------------------------------------------------------------

    public void sendEmail(EmailDetails emailDetails) throws MessagingException {
        MimeMessage mimeMessage = javaMailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");
        helper.setFrom(emailSender);
        helper.setTo(emailDetails.getRecipient());
        helper.setSubject(emailDetails.getSubject());

        MimeMultipart multipart = new MimeMultipart("related");

        MimeBodyPart bodyPart = new MimeBodyPart();
        bodyPart.setContent(emailHeader + emailDetails.getMessageBody() + emailFooter,
                "text/html; charset=UTF-8");
        multipart.addBodyPart(bodyPart);

        ClassPathResource logo = new ClassPathResource("static/waddler.png");
        try {
            if (logo.exists()) {
                MimeBodyPart imagePart = new MimeBodyPart();
                imagePart.setDataHandler(new DataHandler(new FileDataSource(logo.getFile())));
                imagePart.setHeader("Content-ID", "<logo>");
                imagePart.setHeader("Content-Disposition", "inline");
                multipart.addBodyPart(imagePart);
            }
        } catch (IOException e) {
            log.warn("Could not load waddler.png — {}", e.getMessage());
        }

        mimeMessage.setContent(multipart);
        javaMailSender.send(mimeMessage);
    }

    // -----------------------------------------------------------------------
    // Booking emails — use message DTOs, no dependency on Booking entity
    // -----------------------------------------------------------------------

    public void sendBookingCreated(BookingCreatedMessage msg) {
        log.info("[EMAIL] BOOKING_CREATED bookingId={} to={}", msg.getBookingId(), msg.getUserEmail());
        if (!hasEmail(msg.getUserEmail())) return;

        String checkIn  = str(msg.getCheckInDate());
        String checkOut = str(msg.getCheckOutDate());
        String nights   = nightsLabel(msg.getCheckInDate(), msg.getCheckOutDate());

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
                  <tr><td>Total amount</td><td><strong>$%.2f</strong></td></tr>
                  <tr><td>Status</td><td><span class="badge badge-pending">Pending confirmation</span></td></tr>
                </table>
                <p class="text">You'll receive another email once the hotel confirms your booking. Stay tuned!</p>
                """.formatted(name(msg.getRecipientName()), nights, msg.getHotelName(),
                msg.getBookingId(), msg.getHotelName(), checkIn, checkOut,
                msg.getNumberOfGuests(), msg.getTotalPrice());

        trySend(EmailDetails.builder()
                .recipient(msg.getUserEmail())
                .subject("Waddler — Booking #" + msg.getBookingId() + " Received")
                .messageBody(body)
                .build());
    }

    public void sendBookingConfirmed(BookingConfirmedMessage msg) {
        log.info("[EMAIL] BOOKING_CONFIRMED bookingId={} to={}", msg.getBookingId(), msg.getUserEmail());
        if (!hasEmail(msg.getUserEmail())) return;

        String checkIn  = str(msg.getCheckInDate());
        String checkOut = str(msg.getCheckOutDate());
        String nights   = nightsLabel(msg.getCheckInDate(), msg.getCheckOutDate());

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
                  <tr><td>Total amount</td><td><strong>$%.2f</strong></td></tr>
                  <tr><td>Status</td><td><span class="badge badge-success">Confirmed</span></td></tr>
                </table>
                <div class="box box-purple">Your loyalty account has been credited with <strong>20 points</strong> for this booking.</div>
                """.formatted(name(msg.getRecipientName()), nights, msg.getHotelName(),
                msg.getBookingId(), msg.getHotelName(), checkIn, checkOut,
                msg.getNumberOfGuests(), msg.getTotalPrice());

        trySend(EmailDetails.builder()
                .recipient(msg.getUserEmail())
                .subject("Waddler — Booking #" + msg.getBookingId() + " Confirmed!")
                .messageBody(body)
                .build());
    }

    public void sendBookingCancelled(BookingCancelledMessage msg) {
        log.info("[EMAIL] BOOKING_CANCELLED bookingId={} to={}", msg.getBookingId(), msg.getUserEmail());
        if (!hasEmail(msg.getUserEmail())) return;

        BigDecimal refund = Objects.nonNull(msg.getRefundAmount()) ? msg.getRefundAmount() : BigDecimal.ZERO;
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
                  <tr><td>Duration</td><td>%s</td></tr>
                  <tr><td>Status</td><td><span class="badge badge-danger">Cancelled</span></td></tr>
                </table>
                %s
                <p class="text">If you cancelled by mistake or need help, please contact our support team. We hope to see you again soon!</p>
                """.formatted(name(msg.getRecipientName()), msg.getBookingId(), msg.getHotelName(),
                str(msg.getCheckInDate()), str(msg.getCheckOutDate()),
                nightsLabel(msg.getCheckInDate(), msg.getCheckOutDate()), refundLine);

        trySend(EmailDetails.builder()
                .recipient(msg.getUserEmail())
                .subject("Waddler — Booking #" + msg.getBookingId() + " Cancelled")
                .messageBody(body)
                .build());
    }

    public void sendCancellationDenied(BookingCancellationDeniedMessage msg) {
        log.info("[EMAIL] BOOKING_CANCELLATION_DENIED bookingId={} to={}", msg.getBookingId(), msg.getUserEmail());
        if (!hasEmail(msg.getUserEmail())) return;

        int required = Objects.nonNull(msg.getRequiredDaysNotice()) ? msg.getRequiredDaysNotice() : 0;

        String body = """
                <h2 class="greeting">Cancellation request denied</h2>
                <p class="text">Hello <strong>%s</strong>, unfortunately your cancellation request could not be processed because it violates the cancellation policy.</p>
                <div class="box box-danger">The policy requires cancellation at least <strong>%d days</strong> before check-in. Your check-in is in <strong>%d days</strong>.</div>
                <table class="info">
                  <tr><td>Hotel</td><td>%s</td></tr>
                  <tr><td>Check-in</td><td>%s</td></tr>
                  <tr><td>Days until check-in</td><td>%d days</td></tr>
                  <tr><td>Required notice</td><td>%d days before check-in</td></tr>
                </table>
                <p class="text">If you have any questions, please contact our support team.</p>
                """.formatted(name(msg.getRecipientName()), required, msg.getDaysUntilCheckIn(),
                msg.getHotelName(), str(msg.getCheckInDate()),
                msg.getDaysUntilCheckIn(), required);

        trySend(EmailDetails.builder()
                .recipient(msg.getUserEmail())
                .subject("Waddler — Cancellation Request Denied for Booking #" + msg.getBookingId())
                .messageBody(body)
                .build());
    }

    // -----------------------------------------------------------------------
    // Helpers
    // -----------------------------------------------------------------------

    private void trySend(EmailDetails details) {
        try {
            sendEmail(details);
            log.info("Email sent to={} subject={}", details.getRecipient(), details.getSubject());
        } catch (Exception e) {
            log.warn("Email send failed to={}: {} — notification record still persisted",
                    details.getRecipient(), e.getMessage());
        }
    }

    private boolean hasEmail(String email) {
        return email != null && !email.isBlank();
    }

    private String name(String n) {
        return (n != null && !n.isBlank()) ? n : "Guest";
    }

    private String str(Object o) {
        return o != null ? o.toString() : "N/A";
    }

    private String nightsLabel(LocalDate checkIn, LocalDate checkOut) {
        if (checkIn == null || checkOut == null) return "N/A";
        long nights = ChronoUnit.DAYS.between(checkIn, checkOut);
        return nights + (nights == 1 ? " night" : " nights");
    }
}
