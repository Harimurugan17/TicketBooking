package com.ticketbooking.service;

import com.ticketbooking.kafka.event.BookingCancelledEvent;
import com.ticketbooking.kafka.event.BookingCreatedEvent;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;

/**
 * EmailService — sends HTML booking confirmation and cancellation emails via SMTP.
 * Activate by setting MAIL_ENABLED=true and providing MAIL_USERNAME / MAIL_PASSWORD env vars.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${app.mail.from}")
    private String fromAddress;

    @Value("${app.mail.enabled:false}")
    private boolean emailEnabled;

    private static final DateTimeFormatter DATE_FMT =
            DateTimeFormatter.ofPattern("E, dd MMM yyyy 'at' hh:mm a");

    // ── Booking Confirmation ─────────────────────────────────────────────────

    @Async
    public void sendBookingConfirmation(BookingCreatedEvent ev) {
        if (!emailEnabled) {
            log.info("[EMAIL DISABLED] Would send booking confirmation to {} for booking #{}",
                    ev.userEmail(), ev.bookingId());
            return;
        }
        try {
            String subject = String.format("✅ Booking Confirmed — %s (#%d)", ev.eventTitle(), ev.bookingId());
            String html    = buildConfirmationHtml(ev);
            sendHtml(ev.userEmail(), subject, html);
            log.info("[EMAIL SENT] Booking confirmation → {}", ev.userEmail());
        } catch (Exception e) {
            log.error("[EMAIL FAILED] Could not send confirmation to {}: {}", ev.userEmail(), e.getMessage());
        }
    }

    // ── Cancellation Notice ──────────────────────────────────────────────────

    @Async
    public void sendCancellationNotice(BookingCancelledEvent ev) {
        if (!emailEnabled) {
            log.info("[EMAIL DISABLED] Would send cancellation notice for booking #{}", ev.bookingId());
            return;
        }
        try {
            String subject = String.format("🚫 Booking Cancelled — #%d", ev.bookingId());
            String html    = buildCancellationHtml(ev);
            sendHtml(ev.userEmail() != null ? ev.userEmail() : fromAddress, subject, html);
            log.info("[EMAIL SENT] Cancellation notice → booking #{}", ev.bookingId());
        } catch (Exception e) {
            log.error("[EMAIL FAILED] Could not send cancellation for booking #{}: {}", ev.bookingId(), e.getMessage());
        }
    }

    // ── Private helpers ──────────────────────────────────────────────────────

    private void sendHtml(String to, String subject, String html) throws MessagingException {
        MimeMessage msg = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(msg, true, "UTF-8");
        helper.setFrom(fromAddress);
        helper.setTo(to);
        helper.setSubject(subject);
        helper.setText(html, true);
        mailSender.send(msg);
    }

    private String buildConfirmationHtml(BookingCreatedEvent ev) {
        String seats = ev.seatNumbers() == null || ev.seatNumbers().isEmpty()
                ? "—" : String.join(", ", ev.seatNumbers());
        String date  = ev.createdAt() != null ? ev.createdAt().format(DATE_FMT) : "—";
        BigDecimal total = ev.totalAmount() != null ? ev.totalAmount() : BigDecimal.ZERO;

        return """
            <!DOCTYPE html>
            <html lang="en">
            <head>
              <meta charset="UTF-8"/>
              <meta name="viewport" content="width=device-width,initial-scale=1"/>
              <title>Booking Confirmed</title>
            </head>
            <body style="margin:0;padding:0;background:#0D0F14;font-family:Inter,Arial,sans-serif;color:#E8EAF6">
              <table width="100%%" cellpadding="0" cellspacing="0" style="background:#0D0F14;padding:40px 0">
                <tr><td align="center">
                  <table width="560" cellpadding="0" cellspacing="0" style="background:#161B27;border-radius:16px;border:1px solid rgba(255,255,255,0.07);overflow:hidden">

                    <!-- Header banner -->
                    <tr>
                      <td style="background:linear-gradient(135deg,#6C63FF,#FF6584);padding:32px 40px;text-align:center">
                        <div style="font-size:2.5rem">🎫</div>
                        <h1 style="margin:12px 0 4px;font-size:1.6rem;color:#fff">Booking Confirmed!</h1>
                        <p style="margin:0;color:rgba(255,255,255,0.8);font-size:0.9rem">Your ticket is ready</p>
                      </td>
                    </tr>

                    <!-- Booking details -->
                    <tr>
                      <td style="padding:32px 40px">
                        <p style="color:#A5ADCF;margin:0 0 24px;font-size:0.9rem">
                          Hi there! Your booking has been successfully confirmed. Here are your details:
                        </p>

                        <!-- Reference badge -->
                        <div style="background:#1E2536;border-radius:10px;padding:12px 20px;text-align:center;border:1px solid rgba(108,99,255,0.3);margin-bottom:24px">
                          <div style="font-size:0.7rem;text-transform:uppercase;letter-spacing:1px;color:#5C637A;margin-bottom:4px">Booking Reference</div>
                          <div style="font-family:monospace;font-size:1.4rem;font-weight:800;color:#6C63FF">#%d</div>
                        </div>

                        <!-- Info grid -->
                        <table width="100%%" cellpadding="0" cellspacing="0">
                          <tr>
                            <td style="padding:0 8px 12px 0;width:50%%">
                              <div style="background:#1E2536;border-radius:10px;padding:14px;border:1px solid rgba(255,255,255,0.07)">
                                <div style="font-size:0.68rem;text-transform:uppercase;letter-spacing:0.5px;color:#5C637A;margin-bottom:6px">🎪 Event</div>
                                <div style="font-weight:700;font-size:0.95rem">%s</div>
                              </div>
                            </td>
                            <td style="padding:0 0 12px 8px;width:50%%">
                              <div style="background:#1E2536;border-radius:10px;padding:14px;border:1px solid rgba(255,255,255,0.07)">
                                <div style="font-size:0.68rem;text-transform:uppercase;letter-spacing:0.5px;color:#5C637A;margin-bottom:6px">📅 Booked On</div>
                                <div style="font-weight:600;font-size:0.85rem">%s</div>
                              </div>
                            </td>
                          </tr>
                          <tr>
                            <td style="padding:0 8px 12px 0">
                              <div style="background:#1E2536;border-radius:10px;padding:14px;border:1px solid rgba(255,255,255,0.07)">
                                <div style="font-size:0.68rem;text-transform:uppercase;letter-spacing:0.5px;color:#5C637A;margin-bottom:6px">🪑 Seats</div>
                                <div style="font-weight:600;font-size:0.85rem">%s</div>
                              </div>
                            </td>
                            <td style="padding:0 0 12px 8px">
                              <div style="background:#1E2536;border-radius:10px;padding:14px;border:1px solid rgba(255,255,255,0.07)">
                                <div style="font-size:0.68rem;text-transform:uppercase;letter-spacing:0.5px;color:#5C637A;margin-bottom:6px">💳 Total Charged</div>
                                <div style="font-weight:800;font-size:1.1rem;color:#F5A623">₹%s</div>
                              </div>
                            </td>
                          </tr>
                        </table>

                        <!-- Policy note -->
                        <div style="background:rgba(67,217,152,0.07);border:1px solid rgba(67,217,152,0.25);border-radius:10px;padding:12px 16px;margin-top:8px;font-size:0.82rem;color:#43D998">
                          ✅ Free cancellation up to 24 hours before the event.
                        </div>
                      </td>
                    </tr>

                    <!-- Footer -->
                    <tr>
                      <td style="background:#0D0F14;padding:24px 40px;text-align:center;border-top:1px solid rgba(255,255,255,0.07)">
                        <p style="margin:0;font-size:0.78rem;color:#5C637A">
                          This is an automated confirmation from <strong style="color:#6C63FF">TicketBook</strong>.<br/>
                          Please do not reply to this email.
                        </p>
                      </td>
                    </tr>

                  </table>
                </td></tr>
              </table>
            </body>
            </html>
            """.formatted(ev.bookingId(), ev.eventTitle(), date, seats,
                String.format("%.2f", total));
    }

    private String buildCancellationHtml(BookingCancelledEvent ev) {
        return """
            <!DOCTYPE html>
            <html lang="en">
            <head><meta charset="UTF-8"/><title>Booking Cancelled</title></head>
            <body style="margin:0;padding:0;background:#0D0F14;font-family:Inter,Arial,sans-serif;color:#E8EAF6">
              <table width="100%%" cellpadding="0" cellspacing="0" style="background:#0D0F14;padding:40px 0">
                <tr><td align="center">
                  <table width="560" cellpadding="0" cellspacing="0" style="background:#161B27;border-radius:16px;border:1px solid rgba(255,255,255,0.07);overflow:hidden">
                    <tr>
                      <td style="background:linear-gradient(135deg,#e74c3c,#c0392b);padding:32px 40px;text-align:center">
                        <div style="font-size:2rem">🚫</div>
                        <h1 style="margin:12px 0 4px;font-size:1.4rem;color:#fff">Booking Cancelled</h1>
                      </td>
                    </tr>
                    <tr>
                      <td style="padding:32px 40px;text-align:center">
                        <p style="color:#A5ADCF;margin:0 0 16px">
                          Your booking <strong style="color:#fff">#%d</strong> has been cancelled.
                        </p>
                        <p style="color:#5C637A;font-size:0.82rem;margin:0">
                          If you did not request this cancellation, please contact support.
                        </p>
                      </td>
                    </tr>
                    <tr>
                      <td style="background:#0D0F14;padding:20px 40px;text-align:center;border-top:1px solid rgba(255,255,255,0.07)">
                        <p style="margin:0;font-size:0.78rem;color:#5C637A">Automated message from <strong style="color:#6C63FF">TicketBook</strong></p>
                      </td>
                    </tr>
                  </table>
                </td></tr>
              </table>
            </body>
            </html>
            """.formatted(ev.bookingId());
    }
}
