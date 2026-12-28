package com.clinic.booking.dto;
import jakarta.validation.constraints.*;
import java.time.*;
public record BookingRequest(
 @NotNull Long doctorId, @NotNull LocalDate date, @NotNull LocalTime startTime,
 @NotBlank @Size(max=120) String name,
 @NotBlank @Pattern(regexp="[+0-9 ()-]{7,25}") String mobile,
 @NotBlank @Email @Size(max=254) String email,
 @NotNull @Min(0) @Max(120) Integer age, @Size(max=40) String gender,
 @NotBlank @Size(max=1000) String reason) {}
