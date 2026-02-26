package com.ticketbooking.kafka.event;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record BookingCreatedEvent(
        Long bookingId,
        Long userId,
        String userEmail,
        Long eventId,
        String eventTitle,
        List<String> seatNumbers,
        BigDecimal totalAmount,
        LocalDateTime createdAt
) implements Serializable {}
