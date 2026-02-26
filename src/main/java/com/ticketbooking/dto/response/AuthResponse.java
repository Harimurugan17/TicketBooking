package com.ticketbooking.dto.response;

public record AuthResponse(String token, String email, String role) {}
