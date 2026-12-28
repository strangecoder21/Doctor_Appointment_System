package com.clinic.booking.dto;
import java.time.*;
import com.clinic.booking.entity.Status;
public record BookingView(String bookingId, Long doctorId, String doctorName, LocalDate date,
 LocalTime startTime, LocalTime endTime, Status status) {}
