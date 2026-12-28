package com.clinic.booking.service;
import com.clinic.booking.entity.*;
import com.clinic.booking.dto.AppointmentSummary;
import com.clinic.booking.exception.*;
import com.clinic.booking.repository.AppointmentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.jdbc.core.JdbcTemplate;
import java.time.*;
import java.util.*;
@Service
public class ScheduleService {
 private final AppointmentRepository appointments;
 private final JdbcTemplate jdbc;
 public ScheduleService(AppointmentRepository appointments, JdbcTemplate jdbc) {
  this.appointments=appointments; this.jdbc=jdbc;
 }
 @Transactional(readOnly=true)
 public List<AppointmentSummary> search(LocalDate from, LocalDate to, String query) {
  if(from!=null && to!=null && from.isAfter(to)) throw new InvalidRequest("Invalid date range.");
  String q=query==null?"":query.trim().toLowerCase(Locale.ROOT);
  return appointments.findAll().stream()
   .filter(a->from==null || !a.appointmentDate.isBefore(from))
   .filter(a->to==null || !a.appointmentDate.isAfter(to))
   .filter(a->q.isEmpty() || a.patient.fullName.toLowerCase(Locale.ROOT).contains(q) || a.patient.mobileNumber.contains(q))
   .sorted(Comparator.comparing((Appointment a)->a.appointmentDate).thenComparing(a->a.startTime))
   .map(this::summary).toList();
 }
 @Transactional
 public AppointmentSummary complete(String id) {
  List<String> rows=jdbc.query("SELECT id FROM appointment WHERE id=? FOR UPDATE",(rs,n)->rs.getString(1),id);
  if(rows.isEmpty()) throw new NotFound();
  Appointment a=appointments.findById(id).orElseThrow(NotFound::new);
  if(a.status==Status.CANCELLED) throw new InvalidRequest("Cancelled appointments cannot be completed.");
  a.status=Status.COMPLETED; a.updatedAt=LocalDateTime.now();
  return summary(a);
 }
 private AppointmentSummary summary(Appointment a) {
  Patient p=a.patient;
  return new AppointmentSummary(a.id,p.fullName,p.mobileNumber,p.email,p.age,a.reason,
   a.appointmentDate,a.startTime,a.endTime,a.status);
 }
}
