package com.ticketbooking.dto.response;

import com.ticketbooking.domain.enums.BookingStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record BookingResponse(
        Long bookingId,
        BookingStatus status,
        BigDecimal totalAmount,
        String eventTitle,
        LocalDateTime eventDate,
        List<String> seatNumbers,
        LocalDateTime bookedAt
) {}
