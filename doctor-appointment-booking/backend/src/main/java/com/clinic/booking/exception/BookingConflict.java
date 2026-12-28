package com.clinic.booking.exception;
public class BookingConflict extends RuntimeException {
 public BookingConflict() { super("Sorry, this slot has just been booked. Please select another available time."); }
}
