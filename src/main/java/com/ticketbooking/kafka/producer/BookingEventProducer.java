package com.ticketbooking.kafka.producer;

import com.ticketbooking.kafka.event.BookingCancelledEvent;
import com.ticketbooking.kafka.event.BookingCreatedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class BookingEventProducer {

    private static final String BOOKING_CREATED_TOPIC   = "booking.created";
    private static final String BOOKING_CANCELLED_TOPIC = "booking.cancelled";

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public void publishBookingCreated(BookingCreatedEvent event) {
        try {
            kafkaTemplate.send(BOOKING_CREATED_TOPIC, event.bookingId().toString(), event);
            log.info("Published BookingCreatedEvent for bookingId={}", event.bookingId());
        } catch (Exception e) {
            log.warn("Kafka unavailable - BookingCreatedEvent not sent for bookingId={}: {}",
                    event.bookingId(), e.getMessage());
        }
    }

    public void publishBookingCancelled(BookingCancelledEvent event) {
        try {
            kafkaTemplate.send(BOOKING_CANCELLED_TOPIC, event.bookingId().toString(), event);
            log.info("Published BookingCancelledEvent for bookingId={}", event.bookingId());
        } catch (Exception e) {
            log.warn("Kafka unavailable - BookingCancelledEvent not sent for bookingId={}: {}",
                    event.bookingId(), e.getMessage());
        }
    }
}
