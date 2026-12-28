package com.clinic.booking.service;
import com.clinic.booking.entity.*;
import com.clinic.booking.dto.*;
import com.clinic.booking.repository.*;
import com.clinic.booking.exception.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import java.sql.SQLException;
import org.springframework.beans.factory.annotation.Value;
import java.time.*;
import java.util.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
@Service
public class BookingService {
 private static final Logger log=LoggerFactory.getLogger(BookingService.class);
 private final NotificationOutbox outbox;
 private final DoctorRepository doctors;
 private final PatientRepository patients;
 private final AppointmentRepository appointments;
 private final JdbcTemplate jdbc;
 private final ZoneId zone;
 public BookingService(DoctorRepository doctors, PatientRepository patients, AppointmentRepository appointments,
   JdbcTemplate jdbc, @Value("${clinic.zone}") String zone, NotificationOutbox outbox) {
  this.doctors=doctors; this.patients=patients; this.appointments=appointments; this.jdbc=jdbc; this.zone=ZoneId.of(zone); this.outbox=outbox;
 }
 private LocalDateTime now() { return LocalDateTime.now(zone); }
 private Doctor doctor(Long id) { return doctors.findById(id).orElseThrow(NotFound::new); }
 public List<LocalTime> times(Doctor d) {
  List<LocalTime> result=new ArrayList<>();
  LocalTime t=d.availabilityStart;
  while (t.plusMinutes(d.slotDuration).isAfter(t) && !t.plusMinutes(d.slotDuration).isAfter(d.availabilityEnd)) {
   result.add(t); t=t.plusMinutes(d.slotDuration);
  }
  return result;
 }
 @Transactional(readOnly=true)
 public List<SlotView> slots(Long id, LocalDate date) {
  Doctor d=doctor(id);
  Set<LocalTime> reserved=new HashSet<>(jdbc.query("SELECT start_time FROM slot_reservation WHERE doctor_id=? AND appointment_date=?",
   (rs,n)->rs.getTime(1).toLocalTime(),id,java.sql.Date.valueOf(date)));
  return times(d).stream().map(t->new SlotView(t,t.plusMinutes(d.slotDuration),
   !reserved.contains(t) && date.atTime(t).isAfter(now()))).toList();
 }
 @Transactional
 public BookingView book(BookingRequest r) {
  Doctor d=doctor(r.doctorId());
  if (!times(d).contains(r.startTime()) || !r.date().atTime(r.startTime()).isAfter(now()))
   throw new InvalidRequest("Select a future consultation slot.");
  Patient p=new Patient(); p.fullName=r.name().trim(); p.mobileNumber=r.mobile().trim();
  p.email=r.email().trim(); p.age=r.age(); p.gender=r.gender(); p.createdAt=now(); patients.save(p);
  Appointment a=new Appointment(); a.id=UUID.randomUUID().toString(); a.doctor=d; a.patient=p;
  a.appointmentDate=r.date(); a.startTime=r.startTime(); a.endTime=r.startTime().plusMinutes(d.slotDuration);
  a.status=Status.BOOKED; a.reason=r.reason().trim(); a.createdAt=now(); a.updatedAt=a.createdAt;
  appointments.saveAndFlush(a);
  try {
   jdbc.update("INSERT INTO slot_reservation(doctor_id,appointment_date,start_time,appointment_id) VALUES(?,?,?,?)",
    d.id,java.sql.Date.valueOf(r.date()),java.sql.Time.valueOf(r.startTime()),a.id);
  } catch (DataIntegrityViolationException e) {
   Throwable cause=e.getMostSpecificCause();
   if (e instanceof DuplicateKeyException || (cause instanceof SQLException sql &&
       (sql.getErrorCode()==1062 || "23505".equals(sql.getSQLState())))) {
    log.info("Booking conflict doctor={} date={} time={}",d.id,r.date(),r.startTime());
    throw new BookingConflict();
   }
   throw e;
  }
  outbox.enqueue(r.date(),r.startTime());
  log.info("Booking recorded doctor={} date={} time={}",d.id,r.date(),r.startTime());
  return view(a);
 }
 @Transactional(readOnly=true)
 public BookingView get(String id) { return view(appointments.findById(id).orElseThrow(NotFound::new)); }
 @Transactional
 public BookingView cancel(String id) {
  // Serialize state changes for this appointment before releasing its reservation.
  List<String> rows=jdbc.query("SELECT id FROM appointment WHERE id=? FOR UPDATE",(rs,n)->rs.getString(1),id);
  if(rows.isEmpty()) throw new NotFound();
  Appointment a=appointments.findById(id).orElseThrow(NotFound::new);
  if(a.status==Status.COMPLETED) throw new InvalidRequest("Completed appointments cannot be cancelled.");
  a.status=Status.CANCELLED; a.updatedAt=now();
  jdbc.update("DELETE FROM slot_reservation WHERE appointment_id=?",id);
  log.info("Appointment cancelled date={} time={}",a.appointmentDate,a.startTime);
  return view(a);
 }
 private BookingView view(Appointment a) {
  return new BookingView(a.id,a.doctor.id,a.doctor.name,a.appointmentDate,a.startTime,a.endTime,a.status);
 }
}
