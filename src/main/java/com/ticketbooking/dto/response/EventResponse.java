package com.ticketbooking.dto.response;

import com.ticketbooking.domain.enums.EventStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record EventResponse(
        Long id,
        String title,
        String description,
        String category,
        LocalDateTime eventDate,
        BigDecimal basePrice,
        EventStatus status,
        String venueName,
        String venueCity,
        long availableSeats,
        Long venueId
) {}