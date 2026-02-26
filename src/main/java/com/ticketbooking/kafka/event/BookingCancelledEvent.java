package com.ticketbooking.kafka.event;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

public record BookingCancelledEvent(
        Long bookingId,
        Long userId,
        String userEmail,
        Long eventId,
        List<Long> releasedSeatIds,
        LocalDateTime cancelledAt
) implements Serializable {}
