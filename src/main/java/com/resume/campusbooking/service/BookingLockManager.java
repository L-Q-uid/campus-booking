package com.resume.campusbooking.service;

import java.time.LocalDate;
import java.util.function.Supplier;

public interface BookingLockManager {
    <T> T withVenueDateLock(Long venueId, LocalDate bookingDate, Supplier<T> action);
}
