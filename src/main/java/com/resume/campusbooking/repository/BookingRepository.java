package com.resume.campusbooking.repository;

import com.resume.campusbooking.domain.Booking;
import com.resume.campusbooking.domain.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByStudentIdIgnoreCaseOrderByCreatedAtDesc(String studentId);

    long countByStudentIdIgnoreCaseAndStatus(String studentId, BookingStatus status);

    boolean existsByVenueIdAndBookingDateAndStatusAndStartTimeLessThanAndEndTimeGreaterThan(
            Long venueId,
            LocalDate bookingDate,
            BookingStatus status,
            LocalTime endTime,
            LocalTime startTime
    );
}
