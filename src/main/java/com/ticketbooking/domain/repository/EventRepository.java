package com.ticketbooking.domain.repository;

import com.ticketbooking.domain.entity.Event;
import com.ticketbooking.domain.enums.EventStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface EventRepository extends JpaRepository<Event, Long> {

    List<Event> findByStatus(EventStatus status);

    List<Event> findByVenueCityIgnoreCaseAndStatus(String city, EventStatus status);

    @Query("""
        SELECT e FROM Event e
        WHERE (:keyword IS NULL OR LOWER(e.title) LIKE LOWER(CONCAT('%', :keyword, '%')))
          AND (:city IS NULL OR LOWER(e.venue.city) = LOWER(:city))
          AND (:from IS NULL OR e.eventDate >= :from)
          AND e.status = 'UPCOMING'
        ORDER BY e.eventDate ASC
    """)
    List<Event> search(@Param("keyword") String keyword,
                       @Param("city") String city,
                       @Param("from") LocalDateTime from);
}
