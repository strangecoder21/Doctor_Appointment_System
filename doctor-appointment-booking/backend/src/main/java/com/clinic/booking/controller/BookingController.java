package com.clinic.booking.controller;
import com.clinic.booking.service.BookingService;
import com.clinic.booking.repository.DoctorRepository;
import com.clinic.booking.dto.*;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import java.time.*;
import java.util.*;
@RestController @RequestMapping("/api")
public class BookingController {
 private final BookingService service;
 private final DoctorRepository doctors;
 public BookingController(BookingService service, DoctorRepository doctors) { this.service=service; this.doctors=doctors; }
 @GetMapping("/doctors") public List<Map<String,Object>> doctors() {
  return doctors.findAll().stream().map(d->Map.<String,Object>of("id",d.id,"name",d.name,"specialization",d.specialization,
   "availabilityStart",d.availabilityStart,"availabilityEnd",d.availabilityEnd,"slotDuration",d.slotDuration)).toList();
 }
 @GetMapping("/doctors/{id}/slots") public List<SlotView> slots(@PathVariable Long id,@RequestParam LocalDate date) {
  return service.slots(id,date);
 }
 @PostMapping("/appointments") @ResponseStatus(HttpStatus.CREATED)
 public BookingView book(@Valid @RequestBody BookingRequest request) { return service.book(request); }
 @GetMapping("/appointments/{id}") public BookingView get(@PathVariable String id) { return service.get(id); }
 @PostMapping("/appointments/{id}/cancel") public BookingView cancel(@PathVariable String id) { return service.cancel(id); }
}
