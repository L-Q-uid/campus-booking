package com.resume.campusbooking.dto;

import com.resume.campusbooking.domain.Venue;

import java.io.Serializable;

public record VenueResponse(
        Long id,
        String name,
        String type,
        String location,
        int capacity,
        String description
) implements Serializable {
    public static VenueResponse from(Venue venue) {
        return new VenueResponse(
                venue.getId(),
                venue.getName(),
                venue.getType(),
                venue.getLocation(),
                venue.getCapacity(),
                venue.getDescription()
        );
    }
}
