package com.ticketbooking.kafka.consumer;

import com.ticketbooking.kafka.event.BookingCancelledEvent;
import com.ticketbooking.kafka.event.BookingCreatedEvent;
import com.ticketbooking.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * Listens to booking Kafka events and triggers email notifications via EmailService.
 * Email sending is async and guarded by app.mail.enabled — safe to run without SMTP credentials.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class NotificationConsumer {

    private final EmailService emailService;

    @KafkaListener(topics = "booking.created", groupId = "ticket-booking-group",
            containerFactory = "kafkaListenerContainerFactory")
    public void onBookingCreated(BookingCreatedEvent event) {
        log.info("Booking created event received: booking #{} for {}", event.bookingId(), event.userEmail());
        emailService.sendBookingConfirmation(event);
    }

    @KafkaListener(topics = "booking.cancelled", groupId = "ticket-booking-group",
            containerFactory = "kafkaListenerContainerFactory")
    public void onBookingCancelled(BookingCancelledEvent event) {
        log.info("Booking cancelled event received: booking #{}", event.bookingId());
        emailService.sendCancellationNotice(event);
    }
}
