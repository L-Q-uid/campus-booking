package com.resume.campusbooking.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.LocalTime;

public record BookingRequest(
        @NotBlank(message = "学号不能为空")
        String studentId,

        @NotBlank(message = "姓名不能为空")
        String studentName,

        @NotNull(message = "预约场地不能为空")
        @Positive(message = "预约场地格式不正确")
        Long venueId,

        @NotNull(message = "预约日期不能为空")
        @FutureOrPresent(message = "不能预约过去的日期")
        LocalDate bookingDate,

        @NotNull(message = "开始时间不能为空")
        LocalTime startTime,

        @NotNull(message = "结束时间不能为空")
        LocalTime endTime,

        @NotBlank(message = "预约用途不能为空")
        @Size(min = 2, max = 255, message = "预约用途需要填写 2 至 255 个字")
        String purpose
) {
}
