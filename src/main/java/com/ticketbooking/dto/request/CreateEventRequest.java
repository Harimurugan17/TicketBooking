package com.ticketbooking.dto.request;

import com.ticketbooking.domain.enums.EventStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record CreateEventRequest(
        @NotBlank String title,
        String description,
        String category,           // e.g. Music, Sports, Theatre, Comedy, Art
        @NotNull LocalDateTime eventDate,
        @NotNull @Positive BigDecimal basePrice,
        @NotNull Long venueId,
        EventStatus status          // optional — null means keep UPCOMING for create
) {}
