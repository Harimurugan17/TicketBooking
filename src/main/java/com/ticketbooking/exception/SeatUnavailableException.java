package com.ticketbooking.exception;

public class SeatUnavailableException extends RuntimeException {
    public SeatUnavailableException(Long seatId) {
        super("Seat is not available: " + seatId);
    }
    public SeatUnavailableException(String message) {
        super(message);
    }
}
