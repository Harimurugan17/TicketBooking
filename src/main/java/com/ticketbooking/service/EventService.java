package com.ticketbooking.service;

import com.ticketbooking.domain.entity.Event;
import com.ticketbooking.domain.entity.Seat;
import com.ticketbooking.domain.entity.Venue;
import com.ticketbooking.domain.enums.EventStatus;
import com.ticketbooking.domain.enums.SeatStatus;
import com.ticketbooking.domain.repository.EventRepository;
import com.ticketbooking.domain.repository.SeatRepository;
import com.ticketbooking.domain.repository.VenueRepository;
import com.ticketbooking.dto.request.CreateEventRequest;
import com.ticketbooking.dto.response.EventResponse;
import com.ticketbooking.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class EventService {

    private final EventRepository eventRepository;
    private final VenueRepository venueRepository;
    private final SeatRepository  seatRepository;

    @Cacheable(value = "events", key = "'search:' + #keyword + ':' + #city")
    @Transactional(readOnly = true)
    public List<EventResponse> searchEvents(String keyword, String city) {
        List<Event> events = eventRepository.search(keyword, city, LocalDateTime.now());
        return events.stream().map(this::toResponse).toList();
    }

    @Cacheable(value = "eventDetails", key = "#id")
    @Transactional(readOnly = true)
    public EventResponse getEvent(Long id) {
        return toResponse(findById(id));
    }

    @CacheEvict(value = {"events", "eventDetails"}, allEntries = true)
    @Transactional
    public EventResponse createEvent(CreateEventRequest request) {
        Venue venue = venueRepository.findById(request.venueId())
                .orElseThrow(() -> new ResourceNotFoundException("Venue", request.venueId()));

        Event event = Event.builder()
                .title(request.title())
                .description(request.description())
                .category(request.category())
                .eventDate(request.eventDate())
                .basePrice(request.basePrice())
                .venue(venue)
                .status(EventStatus.UPCOMING)
                .build();
        Event saved = eventRepository.save(event);

        int capacity = Math.min(venue.getTotalCapacity() > 0 ? venue.getTotalCapacity() : 50, 50);
        generateSeats(saved, request.basePrice(), capacity);

        log.info("Event created: {} (id={}) with {} seats", saved.getTitle(), saved.getId(), capacity);
        return toResponse(saved);
    }

    @CacheEvict(value = {"events", "eventDetails"}, allEntries = true)
    @Transactional
    public EventResponse updateEvent(Long id, CreateEventRequest request) {
        Event event = findById(id);
        Venue venue = venueRepository.findById(request.venueId())
                .orElseThrow(() -> new ResourceNotFoundException("Venue", request.venueId()));
        event.setTitle(request.title());
        event.setDescription(request.description());
        event.setCategory(request.category());
        event.setEventDate(request.eventDate());
        event.setBasePrice(request.basePrice());
        event.setVenue(venue);
        if (request.status() != null) event.setStatus(request.status());
        return toResponse(eventRepository.save(event));
    }

    @CacheEvict(value = {"events", "eventDetails"}, allEntries = true)
    @Transactional
    public void deleteEvent(Long id) {
        Event event = findById(id);
        event.setStatus(EventStatus.CANCELLED);
        eventRepository.save(event);
        log.info("Event cancelled: {}", id);
    }

    public EventResponse generateSeatsForExistingEvent(Long id) {
        Event event = findById(id);
        long existingSeats = seatRepository.countByEventIdAndStatus(event.getId(), SeatStatus.AVAILABLE)
                           + seatRepository.countByEventIdAndStatus(event.getId(), SeatStatus.BOOKED);
        if (existingSeats > 0) {
            log.info("Event {} already has {} seats, skipping generation", id, existingSeats);
            return toResponse(event);
        }
        int capacity = Math.min(event.getVenue().getTotalCapacity() > 0 ? event.getVenue().getTotalCapacity() : 50, 50);
        generateSeats(event, event.getBasePrice(), capacity);
        log.info("Generated seats for existing event id={}", id);
        return toResponse(event);
    }

    public List<EventResponse> getAllEventsForAdmin() {
        return eventRepository.findAll().stream().map(this::toResponse).toList();
    }

    private Event findById(Long id) {
        return eventRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Event", id));
    }

    private EventResponse toResponse(Event e) {
        long available = seatRepository.countByEventIdAndStatus(e.getId(), SeatStatus.AVAILABLE);
        return new EventResponse(
                e.getId(), e.getTitle(), e.getDescription(), e.getCategory(), e.getEventDate(),
                e.getBasePrice(), e.getStatus(),
                e.getVenue().getName(), e.getVenue().getCity(), available, e.getVenue().getId());
    }

    /**
     * 50 seats: 10% VIP (5), 20% GOLD (10), 30% SILVER (15), 40% GENERAL (20)
     * Prefixes: V=VIP, G=GOLD, S=SILVER, N=GENERAL
     */
    private void generateSeats(Event event, BigDecimal basePrice, int totalSeats) {
        String[] sections    = {"VIP",  "GOLD", "SILVER", "GENERAL"};
        char[]   prefixes    = {'V',    'G',    'S',      'N'};
        int[]    weights     = {10,     20,     30,       40};
        double[] multipliers = {3.0,    2.0,    1.5,      1.0};

        List<Seat> seats = new ArrayList<>();
        for (int s = 0; s < sections.length; s++) {
            int count = Math.max(1, (totalSeats * weights[s]) / 100);
            BigDecimal price = basePrice.multiply(BigDecimal.valueOf(multipliers[s]));
            for (int i = 1; i <= count; i++) {
                seats.add(Seat.builder()
                        .event(event)
                        .seatNumber(prefixes[s] + String.format("%03d", i))
                        .section(sections[s])
                        .price(price)
                        .status(SeatStatus.AVAILABLE)
                        .build());
            }
        }
        seatRepository.saveAll(seats);
        log.info("Generated {} seats for event id={}", seats.size(), event.getId());
    }
}
