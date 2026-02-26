package com.ticketbooking.controller;

import com.ticketbooking.dto.response.EventResponse;
import com.ticketbooking.dto.response.SeatResponse;
import com.ticketbooking.service.EventService;
import com.ticketbooking.service.SeatInventoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/events")
@RequiredArgsConstructor
@Tag(name = "Events")
public class EventController {

    private final EventService eventService;
    private final SeatInventoryService seatInventoryService;

    @GetMapping
    @Operation(summary = "Search upcoming events by keyword and/or city")
    public ResponseEntity<List<EventResponse>> search(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String city) {
        return ResponseEntity.ok(eventService.searchEvents(keyword, city));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get event details by ID")
    public ResponseEntity<EventResponse> getEvent(@PathVariable Long id) {
        return ResponseEntity.ok(eventService.getEvent(id));
    }

    @GetMapping("/{id}/seats")
    @Operation(summary = "Get available seats for an event")
    public ResponseEntity<List<SeatResponse>> getSeats(@PathVariable Long id) {
        return ResponseEntity.ok(seatInventoryService.getAvailableSeats(id));
    }
}
