package com.ticketbooking.dto.response;

import com.ticketbooking.domain.enums.SeatStatus;

import java.math.BigDecimal;

public record SeatResponse(
        Long id,
        String seatNumber,
        String section,
        BigDecimal price,
        SeatStatus status
) {}
