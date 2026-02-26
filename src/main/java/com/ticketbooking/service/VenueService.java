package com.ticketbooking.service;

import com.ticketbooking.domain.entity.Venue;
import com.ticketbooking.domain.repository.VenueRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Service for venue-related operations.
 * Keeps business logic out of controllers.
 */
@Service
@RequiredArgsConstructor
public class VenueService {

    private final VenueRepository venueRepository;

    /**
     * Returns all venues, used to populate dropdowns in the admin UI.
     */
    public List<Venue> getAllVenues() {
        return venueRepository.findAll();
    }
}
