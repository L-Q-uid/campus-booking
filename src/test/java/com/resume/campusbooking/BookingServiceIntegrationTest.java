package com.resume.campusbooking;

import com.resume.campusbooking.dto.BookingRequest;
import com.resume.campusbooking.dto.BookingResponse;
import com.resume.campusbooking.exception.BusinessException;
import com.resume.campusbooking.repository.VenueRepository;
import com.resume.campusbooking.service.BookingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDate;
import java.time.LocalTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
class BookingServiceIntegrationTest {
    @Autowired
    private BookingService bookingService;

    @Autowired
    private VenueRepository venueRepository;

    private Long venueId;

    @BeforeEach
    void setUp() {
        venueId = venueRepository.findAll().get(0).getId();
    }

    @Test
    void createsAndCancelsBooking() {
        BookingResponse created = bookingService.create(request("20260001", venueId, 9, 10));

        assertThat(created.id()).isNotNull();
        assertThat(created.status()).isEqualTo("ACTIVE");
        assertThat(bookingService.findByStudentId("20260001")).hasSize(1);

        BookingResponse cancelled = bookingService.cancel(created.id());
        assertThat(cancelled.status()).isEqualTo("CANCELLED");
    }

    @Test
    void rejectsOverlappingBooking() {
        bookingService.create(request("20260002", venueId, 9, 11));

        assertThatThrownBy(() -> bookingService.create(request("20260003", venueId, 10, 12)))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("已被预约");
    }

    @Test
    void rejectsFourthActiveBooking() {
        Long secondVenue = venueRepository.findAll().get(1).getId();
        Long thirdVenue = venueRepository.findAll().get(2).getId();
        Long fourthVenue = venueRepository.findAll().get(3).getId();

        bookingService.create(request("20260004", venueId, 8, 9));
        bookingService.create(request("20260004", secondVenue, 9, 10));
        bookingService.create(request("20260004", thirdVenue, 10, 11));

        assertThatThrownBy(() -> bookingService.create(request("20260004", fourthVenue, 11, 12)))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("最多只能保留 3 个");
    }

    private BookingRequest request(String studentId, Long requestVenueId, int startHour, int endHour) {
        return new BookingRequest(
                studentId,
                "测试同学",
                requestVenueId,
                LocalDate.now().plusDays(1),
                LocalTime.of(startHour, 0),
                LocalTime.of(endHour, 0),
                "课程项目讨论"
        );
    }
}
