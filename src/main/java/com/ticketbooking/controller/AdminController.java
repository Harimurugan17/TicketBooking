package com.ticketbooking.controller;

import com.ticketbooking.domain.enums.BookingStatus;
import com.ticketbooking.domain.repository.BookingRepository;
import com.ticketbooking.service.VenueService;
import com.ticketbooking.domain.entity.Venue;
import com.ticketbooking.dto.request.CreateEventRequest;
import com.ticketbooking.dto.response.EventResponse;
import com.ticketbooking.service.EventService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin — Event Management")
public class AdminController {

    private final EventService     eventService;
    private final VenueService     venueService;
    private final BookingRepository bookingRepository;

    @Value("${app.mail.enabled:false}")
    private boolean mailEnabled;

    // ── Health / Stats ───────────────────────────────────────────────────────

    @GetMapping("/health")
    @Operation(summary = "Admin system health check")
    public ResponseEntity<Map<String, Object>> health() {
        return ResponseEntity.ok(Map.of("api", true, "mail", mailEnabled, "db", true));
    }

    @GetMapping("/stats")
    @Operation(summary = "Admin revenue & booking statistics")
    public ResponseEntity<Map<String, Object>> stats() {
        BigDecimal totalRevenue    = bookingRepository.getTotalRevenue();
        long confirmedBookings     = bookingRepository.countByStatus(BookingStatus.CONFIRMED);
        long cancelledBookings     = bookingRepository.countByStatus(BookingStatus.CANCELLED);
        List<Object[]> topRaw      = bookingRepository.getRevenueByEvent(PageRequest.of(0, 5));

        List<Map<String, Object>> topEvents = topRaw.stream().map(row -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("title",    row[0]);
            m.put("bookings", row[1]);
            m.put("revenue",  row[2]);
            return m;
        }).toList();

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("totalRevenue",      totalRevenue != null ? totalRevenue : BigDecimal.ZERO);
        result.put("totalBookings",     confirmedBookings);
        result.put("cancelledBookings", cancelledBookings);
        result.put("mail",              mailEnabled);
        result.put("topEvents",         topEvents);
        return ResponseEntity.ok(result);
    }

    // ── Events ───────────────────────────────────────────────────────────────

    @GetMapping("/events")
    @Operation(summary = "List all events (admin view)")
    public ResponseEntity<List<EventResponse>> listAll() {
        return ResponseEntity.ok(eventService.getAllEventsForAdmin());
    }

    @PostMapping("/events")
    @Operation(summary = "Create a new event")
    public ResponseEntity<EventResponse> create(@Valid @RequestBody CreateEventRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(eventService.createEvent(request));
    }

    @PutMapping("/events/{id}")
    @Operation(summary = "Update an event")
    public ResponseEntity<EventResponse> update(@PathVariable Long id,
                                                @Valid @RequestBody CreateEventRequest request) {
        return ResponseEntity.ok(eventService.updateEvent(id, request));
    }

    @DeleteMapping("/events/{id}")
    @Operation(summary = "Cancel/delete an event")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        eventService.deleteEvent(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/venues")
    @Operation(summary = "List all venues for dropdown")
    public ResponseEntity<List<Venue>> listVenues() {
        return ResponseEntity.ok(venueService.getAllVenues());
    }

    @PostMapping("/events/{id}/generate-seats")
    @Operation(summary = "Generate seats for an existing event")
    public ResponseEntity<EventResponse> generateSeats(@PathVariable Long id) {
        return ResponseEntity.ok(eventService.generateSeatsForExistingEvent(id));
    }
}