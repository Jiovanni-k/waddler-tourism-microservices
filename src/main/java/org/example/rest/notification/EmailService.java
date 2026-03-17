package org.example.rest.notification;

import jakarta.activation.DataHandler;
import jakarta.activation.FileDataSource;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeBodyPart;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.internet.MimeMultipart;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.time.format.DateTimeFormatter;

@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender javaMailSender;

    @Value("${spring.mail.username}")
    private String emailSender;

    private static final DateTimeFormatter DATE_FORMATTER =
            DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy  •  hh:mm a");

    private final String emailHeader = """
            <html>
            <head>
              <link href="https://fonts.googleapis.com/css2?family=Pacifico&display=swap" rel="stylesheet">
              <style>
                * { font-family: Georgia, "Times New Roman", Times, serif; }
                body, html {
                  margin: 0; padding: 0;
                  background-color: #f0edf7;
                  color: #1a1a2e;
                }
                .email-container {
                  background-color: #ffffff;
                  padding: 0;
                  margin: 30px auto;
                  max-width: 600px;
                  border-radius: 16px;
                  overflow: hidden;
                  box-shadow: 0 4px 20px rgba(0,0,0,0.08);
                }
                .header {
                  background: linear-gradient(135deg, #6b5ce7, #a29bfe);
                  padding: 24px 20px;
                  display: flex;
                  align-items: center;
                  justify-content: center;
                  gap: 14px;
                }
                .header img {
                  height: 64px;
                  border-radius: 14px;
                }
                .header h1 {
                  font-family: "Pacifico", cursive;
                  font-size: 28px;
                  color: #ffffff;
                  margin: 0 0 0 14px;
                  letter-spacing: 1px;
                }
                .content {
                  padding: 32px 36px;
                  color: #1a1a2e;
                  font-size: 15px;
                  line-height: 1.7;
                }
                .content h2 { color: #6b5ce7; margin-top: 0; }
                .password-box {
                  background-color: #f0edf7;
                  border-left: 4px solid #6b5ce7;
                  border-radius: 8px;
                  padding: 14px 20px;
                  font-size: 22px;
                  font-weight: bold;
                  letter-spacing: 3px;
                  color: #1a1a2e;
                  margin: 20px 0;
                  text-align: center;
                }
                .footer {
                  background-color: #f0edf7;
                  padding: 16px;
                  text-align: center;
                  font-size: 12px;
                  color: #666;
                }
                .footer a { color: #6b5ce7; text-decoration: none; }
              </style>
            </head>
            <body>
              <div class="email-container">
                <div class="header">
                  <img src="cid:logo" alt="Waddler Logo"/>
                  <h1>Waddler</h1>
                </div>
                <div class="content">
            """;

    private final String emailFooter = """
                </div>
                <div class="footer">
                  <p>&copy; 2026 Waddler. All rights reserved.</p>
                  <p>Need help? <a href="mailto:waddler.info@gmail.com">Contact Support</a></p>
                </div>
              </div>
            </body>
            </html>
            """;


    public void sendEmail(EmailDetails emailDetails) throws MessagingException {
        MimeMessage mimeMessage = javaMailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");

        helper.setFrom(emailSender);
        helper.setTo(emailDetails.getRecipient());
        helper.setSubject(emailDetails.getSubject());

        MimeMultipart multipart = new MimeMultipart("related");

        MimeBodyPart messageBodyPart = new MimeBodyPart();
        String htmlText = emailHeader + emailDetails.getMessageBody() + emailFooter;
        messageBodyPart.setContent(htmlText, "text/html; charset=UTF-8");
        multipart.addBodyPart(messageBodyPart);

        MimeBodyPart imagePart = new MimeBodyPart();
        ClassPathResource logoResource = new ClassPathResource("static/waddler.png");
        try {
            if (logoResource.exists()) {
                imagePart.setDataHandler(new DataHandler(
                        new FileDataSource(logoResource.getFile())));
                imagePart.setHeader("Content-ID", "<logo>");
                imagePart.setHeader("Content-Disposition", "inline");
                multipart.addBodyPart(imagePart);
            } else {
                System.out.println("Warning: waddler.png not found at resources/static/waddler.png");
            }
        } catch (IOException e) {
            System.out.println("Warning: could not load waddler.png — " + e.getMessage());
        }

        mimeMessage.setContent(multipart);
        javaMailSender.send(mimeMessage);
    }

    public void sendNewPassword(String toEmail, String firstName, String newPassword) throws MessagingException {
        String body = """
                <h2>Password Reset</h2>
                <p>Hello <strong>%s</strong>,</p>
                <p>We received a request to reset your Waddler account password.</p>
                <p>Your new temporary password is:</p>
                <div class="password-box">%s</div>
                <p>Please log in and <strong>change your password immediately</strong>
                from your account settings.</p>
                <p>If you did not request this reset, please contact our support team right away.</p>
                <p>Safe travels,<br/><strong>The Waddler Team 🐧</strong></p>
                """.formatted(firstName, newPassword);

        sendEmail(EmailDetails.builder()
                .recipient(toEmail)
                .subject("Waddler — Your New Temporary Password")
                .messageBody(body)
                .build());
    }

    public void sendBookingPendingToUser(String toEmail, String firstName,
                                         org.example.rest.booking.Booking booking, String hotelName) throws MessagingException {
        String formattedDate = booking.getBookingDate() != null
                ? booking.getBookingDate().format(DATE_FORMATTER)
                : "N/A";

        String body = """
                <h2>Booking Received!</h2>
                <p>Hello <strong>%s</strong>,</p>
                <p>We've received your booking request. The hotel will review and confirm it shortly.</p>
                <table style="width:100%%;border-collapse:collapse;margin:20px 0;">
                  <tr style="background:#f0edf7;">
                    <td style="padding:10px;font-weight:bold;">Booking ID</td>
                    <td style="padding:10px;">#%d</td>
                  </tr>
                  <tr>
                    <td style="padding:10px;font-weight:bold;">Hotel</td>
                    <td style="padding:10px;">%s</td>
                  </tr>
                  <tr style="background:#f0edf7;">
                    <td style="padding:10px;font-weight:bold;">Number of Guests</td>
                    <td style="padding:10px;">%d</td>
                  </tr>
                  <tr>
                    <td style="padding:10px;font-weight:bold;">Total Price</td>
                    <td style="padding:10px;">$%.2f</td>
                  </tr>
                  <tr style="background:#f0edf7;">
                    <td style="padding:10px;font-weight:bold;">Booking Date</td>
                    <td style="padding:10px;">%s</td>
                  </tr>
                </table>
                <p>You'll receive another email once the hotel confirms your booking. Stay tuned!</p>
                <p>Safe travels,<br/><strong>The Waddler Team 🐧</strong></p>
                """.formatted(
                firstName,
                booking.getId(),
                hotelName,
                booking.getNumberOfGuests(),
                booking.getTotalPrice(),
                formattedDate
        );

        sendEmail(EmailDetails.builder()
                .recipient(toEmail)
                .subject("Waddler - Booking #" + booking.getId() + " Received — Awaiting Confirmation")
                .messageBody(body)
                .build());
    }

    public void sendBookingPendingToManager(String toEmail, String managerFirstName,
                                            org.example.rest.booking.Booking booking,
                                            String hotelName, String guestName) throws MessagingException {
        String formattedDate = booking.getBookingDate() != null
                ? booking.getBookingDate().format(DATE_FORMATTER)
                : "N/A";

        String body = """
                <h2>New Booking Request</h2>
                <p>Hello <strong>%s</strong>,</p>
                <p>A new booking has been submitted for <strong>%s</strong> and is awaiting your confirmation.</p>
                <table style="width:100%%;border-collapse:collapse;margin:20px 0;">
                  <tr style="background:#f0edf7;">
                    <td style="padding:10px;font-weight:bold;">Booking ID</td>
                    <td style="padding:10px;">#%d</td>
                  </tr>
                  <tr>
                    <td style="padding:10px;font-weight:bold;">Guest</td>
                    <td style="padding:10px;">%s</td>
                  </tr>
                  <tr style="background:#f0edf7;">
                    <td style="padding:10px;font-weight:bold;">Number of Guests</td>
                    <td style="padding:10px;">%d</td>
                  </tr>
                  <tr>
                    <td style="padding:10px;font-weight:bold;">Total Price</td>
                    <td style="padding:10px;">$%.2f</td>
                  </tr>
                  <tr style="background:#f0edf7;">
                    <td style="padding:10px;font-weight:bold;">Booking Date</td>
                    <td style="padding:10px;">%s</td>
                  </tr>
                </table>
                <p>Please log in to the Waddler dashboard to <strong>confirm or cancel</strong> this booking.</p>
                <p><strong>The Waddler Team 🐧</strong></p>
                """.formatted(
                managerFirstName,
                hotelName,
                booking.getId(),
                guestName,
                booking.getNumberOfGuests(),
                booking.getTotalPrice(),
                formattedDate
        );

        sendEmail(EmailDetails.builder()
                .recipient(toEmail)
                .subject("Waddler - New Booking #" + booking.getId() + " Needs Your Confirmation")
                .messageBody(body)
                .build());
    }

    public void sendBookingConfirmation(String toEmail, String firstName,
                                        org.example.rest.booking.Booking booking, String hotelName) throws MessagingException {
        String formattedDate = booking.getBookingDate() != null
                ? booking.getBookingDate().format(DATE_FORMATTER)
                : "N/A";

        String body = """
                <h2>Booking Confirmed!</h2>
                <p>Hello <strong>%s</strong>,</p>
                <p>Great news! Your booking has been <strong>confirmed</strong>.</p>
                <table style="width:100%%;border-collapse:collapse;margin:20px 0;">
                  <tr style="background:#f0edf7;">
                    <td style="padding:10px;font-weight:bold;">Booking ID</td>
                    <td style="padding:10px;">#%d</td>
                  </tr>
                  <tr>
                    <td style="padding:10px;font-weight:bold;">Hotel</td>
                    <td style="padding:10px;">%s</td>
                  </tr>
                  <tr style="background:#f0edf7;">
                    <td style="padding:10px;font-weight:bold;">Number of Guests</td>
                    <td style="padding:10px;">%d</td>
                  </tr>
                  <tr>
                    <td style="padding:10px;font-weight:bold;">Total Price</td>
                    <td style="padding:10px;">$%.2f</td>
                  </tr>
                  <tr style="background:#f0edf7;">
                    <td style="padding:10px;font-weight:bold;">Booking Date</td>
                    <td style="padding:10px;">%s</td>
                  </tr>
                </table>
                <p>We look forward to welcoming you. Have a wonderful stay!</p>
                <p>Safe travels,<br/><strong>The Waddler Team 🐧</strong></p>
                """.formatted(
                firstName,
                booking.getId(),
                hotelName,
                booking.getNumberOfGuests(),
                booking.getTotalPrice(),
                formattedDate
        );

        sendEmail(EmailDetails.builder()
                .recipient(toEmail)
                .subject("Waddler - Booking #" + booking.getId() + " Confirmed!")
                .messageBody(body)
                .build());
    }

    public void sendBookingCancellation(String toEmail, String firstName,
                                        org.example.rest.booking.Booking booking, String hotelName) throws MessagingException {
        String formattedDate = booking.getBookingDate() != null
                ? booking.getBookingDate().format(DATE_FORMATTER)
                : "N/A";

        String body = """
                <h2>Booking Cancelled</h2>
                <p>Hello <strong>%s</strong>,</p>
                <p>Your booking has been <strong>cancelled</strong>.</p>
                <table style="width:100%%;border-collapse:collapse;margin:20px 0;">
                  <tr style="background:#f0edf7;">
                    <td style="padding:10px;font-weight:bold;">Booking ID</td>
                    <td style="padding:10px;">#%d</td>
                  </tr>
                  <tr>
                    <td style="padding:10px;font-weight:bold;">Hotel</td>
                    <td style="padding:10px;">%s</td>
                  </tr>
                  <tr style="background:#f0edf7;">
                    <td style="padding:10px;font-weight:bold;">Booking Date</td>
                    <td style="padding:10px;">%s</td>
                  </tr>
                  <tr>
                    <td style="padding:10px;font-weight:bold;">Total Price</td>
                    <td style="padding:10px;">$%.2f</td>
                  </tr>
                </table>
                <p>If you cancelled by mistake or need help, please contact our support team.</p>
                <p>We hope to see you again soon!</p>
                <p><strong>The Waddler Team 🐧</strong></p>
                """.formatted(
                firstName,
                booking.getId(),
                hotelName,
                formattedDate,
                booking.getTotalPrice()
        );

        sendEmail(EmailDetails.builder()
                .recipient(toEmail)
                .subject("Waddler - Booking #" + booking.getId() + " Cancelled")
                .messageBody(body)
                .build());
    }

    public void sendContactConfirmation(String toEmail, String senderName,
                                        org.example.rest.contact.Contact contact) throws MessagingException {
        String body = """
                <h2>We've Received Your Message!</h2>
                <p>Hello <strong>%s</strong>,</p>
                <p>Thank you for reaching out to us. We've received your message and will get back to you as soon as possible.</p>
                <table style="width:100%%;border-collapse:collapse;margin:20px 0;">
                  <tr style="background:#f0edf7;">
                    <td style="padding:10px;font-weight:bold;">Subject</td>
                    <td style="padding:10px;">%s</td>
                  </tr>
                  <tr>
                    <td style="padding:10px;font-weight:bold;">Category</td>
                    <td style="padding:10px;">%s</td>
                  </tr>
                  <tr style="background:#f0edf7;">
                    <td style="padding:10px;font-weight:bold;">Submitted</td>
                    <td style="padding:10px;">%s</td>
                  </tr>
                </table>
                <p>Our team typically responds within 24-48 hours.</p>
                <p>Safe travels,<br/><strong>The Waddler Team</strong></p>
                """.formatted(
                senderName,
                contact.getSubject(),
                contact.getCategory().getDisplayName(),
                contact.getCreatedAt() != null ? contact.getCreatedAt().format(DATE_FORMATTER) : "N/A"
        );

        sendEmail(EmailDetails.builder()
                .recipient(toEmail)
                .subject("Waddler - We received your message!")
                .messageBody(body)
                .build());
    }

    public void sendContactNotificationToAdmin(String toEmail, String adminFirstName,
                                               org.example.rest.contact.Contact contact) throws MessagingException {
        String body = """
                <h2>New Contact Request</h2>
                <p>Hello <strong>%s</strong>,</p>
                <p>A new contact request has been submitted and requires your attention.</p>
                <table style="width:100%%;border-collapse:collapse;margin:20px 0;">
                  <tr style="background:#f0edf7;">
                    <td style="padding:10px;font-weight:bold;">Reference ID</td>
                    <td style="padding:10px;">#%d</td>
                  </tr>
                  <tr>
                    <td style="padding:10px;font-weight:bold;">From</td>
                    <td style="padding:10px;">%s (%s)</td>
                  </tr>
                  <tr style="background:#f0edf7;">
                    <td style="padding:10px;font-weight:bold;">Subject</td>
                    <td style="padding:10px;">%s</td>
                  </tr>
                  <tr>
                    <td style="padding:10px;font-weight:bold;">Category</td>
                    <td style="padding:10px;">%s</td>
                  </tr>
                  <tr style="background:#f0edf7;">
                    <td style="padding:10px;font-weight:bold;">Message</td>
                    <td style="padding:10px;">%s</td>
                  </tr>
                </table>
                <p>Please log in to the Waddler dashboard to review and respond to this request.</p>
                <p><strong>The Waddler Team</strong></p>
                """.formatted(
                adminFirstName,
                contact.getId(),
                contact.getSenderName(), contact.getSenderEmail(),
                contact.getSubject(),
                contact.getCategory().getDisplayName(),
                contact.getMessage()
        );

        sendEmail(EmailDetails.builder()
                .recipient(toEmail)
                .subject("Waddler - New Contact Request [" + contact.getCategory().getDisplayName() + "]")
                .messageBody(body)
                .build());
    }

    public void sendContactResolution(String toEmail, String senderName,
                                      org.example.rest.contact.Contact contact) throws MessagingException {
        String body = """
                <h2>Your Request Has Been Resolved</h2>
                <p>Hello <strong>%s</strong>,</p>
                <p>We've reviewed your contact request and have a response for you.</p>
                <table style="width:100%%;border-collapse:collapse;margin:20px 0;">
                  <tr style="background:#f0edf7;">
                    <td style="padding:10px;font-weight:bold;">Your Subject</td>
                    <td style="padding:10px;">%s</td>
                  </tr>
                  <tr>
                    <td style="padding:10px;font-weight:bold;">Resolved On</td>
                    <td style="padding:10px;">%s</td>
                  </tr>
                </table>
                <h3 style="color:#6b5ce7;">Our Response:</h3>
                <p>%s</p>
                <p>If you have further questions, feel free to reach out again.</p>
                <p>Safe travels,<br/><strong>The Waddler Team</strong></p>
                """.formatted(
                senderName,
                contact.getSubject(),
                contact.getResolvedAt() != null ? contact.getResolvedAt().format(DATE_FORMATTER) : "N/A",
                contact.getResolutionMessage()
        );

        sendEmail(EmailDetails.builder()
                .recipient(toEmail)
                .subject("Waddler - We've responded to your request")
                .messageBody(body)
                .build());
    }
}