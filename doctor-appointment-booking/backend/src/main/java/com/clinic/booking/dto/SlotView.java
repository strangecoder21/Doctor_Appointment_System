package com.clinic.booking.dto;
import java.time.LocalTime;
public record SlotView(LocalTime startTime, LocalTime endTime, boolean available) {}
