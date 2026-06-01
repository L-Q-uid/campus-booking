package com.resume.campusbooking.service;

import com.resume.campusbooking.domain.Booking;
import com.resume.campusbooking.domain.BookingStatus;
import com.resume.campusbooking.domain.Venue;
import com.resume.campusbooking.dto.BookingRequest;
import com.resume.campusbooking.dto.BookingResponse;
import com.resume.campusbooking.exception.BusinessException;
import com.resume.campusbooking.repository.BookingRepository;
import com.resume.campusbooking.repository.VenueRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.List;

@Service
public class BookingService {
    private static final int MAX_ACTIVE_BOOKINGS_PER_STUDENT = 3;

    private final BookingRepository bookingRepository;
    private final VenueRepository venueRepository;
    private final BookingLockManager lockManager;
    private final TransactionTemplate transactionTemplate;

    public BookingService(BookingRepository bookingRepository, VenueRepository venueRepository,
                          BookingLockManager lockManager, TransactionTemplate transactionTemplate) {
        this.bookingRepository = bookingRepository;
        this.venueRepository = venueRepository;
        this.lockManager = lockManager;
        this.transactionTemplate = transactionTemplate;
    }

    public BookingResponse create(BookingRequest request) {
        if (!request.endTime().isAfter(request.startTime())) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "结束时间必须晚于开始时间");
        }

        Venue venue = venueRepository.findById(request.venueId())
                .orElseThrow(() -> new BusinessException(HttpStatus.BAD_REQUEST, "预约场地不存在"));

        // Keep the venue lock until the database commit completes.
        return lockManager.withVenueDateLock(venue.getId(), request.bookingDate(),
                () -> transactionTemplate.execute(status -> createUnderLock(request, venue)));
    }

    private BookingResponse createUnderLock(BookingRequest request, Venue venue) {
        if (bookingRepository.countByStudentIdIgnoreCaseAndStatus(
                request.studentId().trim(), BookingStatus.ACTIVE) >= MAX_ACTIVE_BOOKINGS_PER_STUDENT) {
            throw new BusinessException(HttpStatus.CONFLICT, "每位同学最多只能保留 3 个有效预约");
        }

        boolean conflict = bookingRepository
                .existsByVenueIdAndBookingDateAndStatusAndStartTimeLessThanAndEndTimeGreaterThan(
                        venue.getId(),
                        request.bookingDate(),
                        BookingStatus.ACTIVE,
                        request.endTime(),
                        request.startTime()
                );
        if (conflict) {
            throw new BusinessException(HttpStatus.CONFLICT, "该时间段已被预约，请选择其他时间");
        }

        Booking booking = new Booking(
                request.studentId().trim(),
                request.studentName().trim(),
                venue,
                request.bookingDate(),
                request.startTime(),
                request.endTime(),
                request.purpose().trim()
            );
        return BookingResponse.from(bookingRepository.save(booking));
    }

    @Transactional(readOnly = true)
    public List<BookingResponse> findByStudentId(String studentId) {
        if (studentId == null || studentId.isBlank()) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "请输入学号");
        }
        return bookingRepository.findByStudentIdIgnoreCaseOrderByCreatedAtDesc(studentId.trim()).stream()
                .map(BookingResponse::from)
                .toList();
    }

    @Transactional
    public BookingResponse cancel(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new BusinessException(HttpStatus.BAD_REQUEST, "预约记录不存在"));
        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw new BusinessException(HttpStatus.CONFLICT, "该预约已取消");
        }
        booking.cancel();
        return BookingResponse.from(booking);
    }
}
