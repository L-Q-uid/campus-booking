package com.resume.campusbooking.repository;

import com.resume.campusbooking.domain.Venue;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VenueRepository extends JpaRepository<Venue, Long> {
}
