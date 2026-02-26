package com.ticketbooking.service;

import com.ticketbooking.domain.entity.*;
import com.ticketbooking.domain.enums.BookingStatus;
import com.ticketbooking.domain.enums.PaymentStatus;
import com.ticketbooking.domain.repository.*;
import com.ticketbooking.dto.request.CreateBookingRequest;
import com.ticketbooking.dto.response.BookingResponse;
import com.ticketbooking.exception.ResourceNotFoundException;
import com.ticketbooking.kafka.event.BookingCancelledEvent;
import com.ticketbooking.kafka.event.BookingCreatedEvent;
import com.ticketbooking.kafka.producer.BookingEventProducer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class BookingService {

    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final EventRepository eventRepository;
    private final SeatRepository seatRepository;
    private final PaymentRepository paymentRepository;
    private final SeatInventoryService seatInventoryService;
    private final BookingEventProducer eventProducer;

    @Transactional
    @CacheEvict(value = {"events", "eventDetails"}, allEntries = true)
    public BookingResponse createBooking(String userEmail, CreateBookingRequest request) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userEmail));

        Event event = eventRepository.findById(request.eventId())
                .orElseThrow(() -> new ResourceNotFoundException("Event", request.eventId()));

        // Reserve seats (throws SeatUnavailableException or OptimisticLockingException on conflict)
        seatInventoryService.reserveSeats(request.eventId(), request.seatIds());

        List<Seat> bookedSeats = seatRepository.findAllById(request.seatIds());
        BigDecimal total = bookedSeats.stream()
                .map(Seat::getPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Booking booking = Booking.builder()
                .user(user)
                .event(event)
                .seats(bookedSeats)
                .status(BookingStatus.CONFIRMED)
                .totalAmount(total)
                .build();
        booking = bookingRepository.save(booking);

        // Payment stub — generates a random transaction reference
        Payment payment = Payment.builder()
                .booking(booking)
                .amount(total)
                .transactionRef("TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase())
                .status(PaymentStatus.PAID)
                .build();
        paymentRepository.save(payment);

        log.info("Booking confirmed: id={}, user={}, event={}", booking.getId(), userEmail, event.getTitle());

        // Publish Kafka event
        eventProducer.publishBookingCreated(new BookingCreatedEvent(
                booking.getId(), user.getId(), user.getEmail(),
                event.getId(), event.getTitle(),
                bookedSeats.stream().map(Seat::getSeatNumber).toList(),
                total, LocalDateTime.now()));

        return toResponse(booking);
    }

    @Transactional
    @CacheEvict(value = {"events", "eventDetails"}, allEntries = true)
    public void cancelBooking(String userEmail, Long bookingId) {
        Booking booking = bookingRepository.findByIdAndUserId(bookingId,
                        userRepository.findByEmail(userEmail).orElseThrow().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Booking", bookingId));

        booking.setStatus(BookingStatus.CANCELLED);
        bookingRepository.save(booking);

        List<Long> seatIds = booking.getSeats().stream().map(Seat::getId).toList();
        seatInventoryService.releaseSeats(booking.getEvent().getId(), seatIds);
        log.info("Booking cancelled: id={}", bookingId);

        eventProducer.publishBookingCancelled(new BookingCancelledEvent(
                booking.getId(), booking.getUser().getId(), booking.getUser().getEmail(),
                booking.getEvent().getId(), seatIds, LocalDateTime.now()));
    }

    @Transactional(readOnly = true)
    public BookingResponse getBooking(String userEmail, Long bookingId) {
        User user = userRepository.findByEmail(userEmail).orElseThrow();
        Booking booking = bookingRepository.findByIdAndUserId(bookingId, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Booking", bookingId));
        return toResponse(booking);
    }

    @Transactional(readOnly = true)
    public List<BookingResponse> getOrderHistory(String userEmail) {
        User user = userRepository.findByEmail(userEmail).orElseThrow();
        return bookingRepository.findByUserIdOrderByBookedAtDesc(user.getId())
                .stream().map(this::toResponse).toList();
    }

    private BookingResponse toResponse(Booking b) {
        return new BookingResponse(
                b.getId(), b.getStatus(), b.getTotalAmount(),
                b.getEvent().getTitle(), b.getEvent().getEventDate(),
                b.getSeats().stream().map(Seat::getSeatNumber).toList(),
                b.getBookedAt());
    }
}
