package com.clinic.booking.dto;
import com.clinic.booking.entity.Status;
import java.time.*;
public record AppointmentSummary(String bookingId, String patientName, String mobile, String email,
 int age, String reason, LocalDate date, LocalTime startTime, LocalTime endTime, Status status) {}
