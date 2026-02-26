package com.ticketbooking.domain.repository;

import com.ticketbooking.domain.entity.Booking;
import com.ticketbooking.domain.enums.BookingStatus;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {

    List<Booking> findByUserIdOrderByBookedAtDesc(Long userId);
    Optional<Booking> findByIdAndUserId(Long id, Long userId);
    List<Booking> findByUserIdAndStatus(Long userId, BookingStatus status);

    long countByStatus(BookingStatus status);

    @Query("SELECT COALESCE(SUM(b.totalAmount), 0) FROM Booking b WHERE b.status = 'CONFIRMED'")
    BigDecimal getTotalRevenue();

    @Query("SELECT b.event.title, COUNT(b), COALESCE(SUM(b.totalAmount), 0) " +
           "FROM Booking b WHERE b.status = 'CONFIRMED' " +
           "GROUP BY b.event.id, b.event.title " +
           "ORDER BY SUM(b.totalAmount) DESC")
    List<Object[]> getRevenueByEvent(Pageable pageable);
}
