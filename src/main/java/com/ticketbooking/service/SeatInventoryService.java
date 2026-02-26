package com.ticketbooking.service;

import com.ticketbooking.domain.entity.Seat;
import com.ticketbooking.domain.enums.SeatStatus;
import com.ticketbooking.domain.repository.SeatRepository;
import com.ticketbooking.dto.response.SeatResponse;
import com.ticketbooking.exception.SeatUnavailableException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class SeatInventoryService {

    private final SeatRepository seatRepository;

    @Cacheable(value = "seatAvail", key = "#eventId")
    @Transactional(readOnly = true)
    public List<SeatResponse> getAvailableSeats(Long eventId) {
        return seatRepository.findByEventIdAndStatus(eventId, SeatStatus.AVAILABLE)
                .stream()
                .map(s -> new SeatResponse(s.getId(), s.getSeatNumber(),
                        s.getSection(), s.getPrice(), s.getStatus()))
                .toList();
    }

    /**
     * Atomically reserves seats using optimistic locking (@Version on Seat).
     * If two concurrent requests grab the same seat, only the first commit wins;
     * the second will trigger ObjectOptimisticLockingFailureException → HTTP 409.
     */
    @CacheEvict(value = "seatAvail", key = "#eventId")
    @Transactional
    public void reserveSeats(Long eventId, List<Long> seatIds) {
        List<Seat> seats = seatRepository.findByIdInWithOptimisticLock(seatIds);

        if (seats.size() != seatIds.size()) {
            throw new SeatUnavailableException("One or more seats do not exist for this event.");
        }

        for (Seat seat : seats) {
            if (!seat.getEvent().getId().equals(eventId)) {
                throw new SeatUnavailableException("Seat " + seat.getId() + " does not belong to event " + eventId);
            }
            if (seat.getStatus() != SeatStatus.AVAILABLE) {
                throw new SeatUnavailableException(seat.getId());
            }
            seat.setStatus(SeatStatus.BOOKED);
        }
        seatRepository.saveAll(seats);
        log.info("Reserved {} seats for event {}", seats.size(), eventId);
    }

    @CacheEvict(value = "seatAvail", key = "#eventId")
    @Transactional
    public void releaseSeats(Long eventId, List<Long> seatIds) {
        List<Seat> seats = seatRepository.findAllById(seatIds);
        seats.forEach(s -> s.setStatus(SeatStatus.AVAILABLE));
        seatRepository.saveAll(seats);
        log.info("Released {} seats for event {}", seats.size(), eventId);
    }
}
