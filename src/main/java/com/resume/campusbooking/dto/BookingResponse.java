package com.resume.campusbooking.dto;

import com.resume.campusbooking.domain.Booking;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public record BookingResponse(
        Long id,
        String studentId,
        String studentName,
        Long venueId,
        String venueName,
        LocalDate bookingDate,
        LocalTime startTime,
        LocalTime endTime,
        String purpose,
        String status,
        LocalDateTime createdAt
) {
    public static BookingResponse from(Booking booking) {
        return new BookingResponse(
                booking.getId(),
                booking.getStudentId(),
                booking.getStudentName(),
                booking.getVenue().getId(),
                booking.getVenue().getName(),
                booking.getBookingDate(),
                booking.getStartTime(),
                booking.getEndTime(),
                booking.getPurpose(),
                booking.getStatus().name(),
                booking.getCreatedAt()
        );
    }
}
