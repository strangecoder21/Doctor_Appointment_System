package com.clinic.booking.service;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import java.time.*;
@Service
public class NotificationOutbox {
 private final JdbcTemplate jdbc;
 private final boolean enabled;
 public NotificationOutbox(JdbcTemplate jdbc,@Value("${clinic.whatsapp.enabled:false}") boolean enabled) {
  this.jdbc=jdbc; this.enabled=enabled;
 }
 // Called within the booking transaction. No patient names or clinical details are copied.
 public void enqueue(LocalDate date, LocalTime time) {
  if(enabled) jdbc.update("INSERT INTO notification_outbox(appointment_date,start_time,available_at,created_at) VALUES(?,?,UTC_TIMESTAMP(6),UTC_TIMESTAMP(6))",
    java.sql.Date.valueOf(date),java.sql.Time.valueOf(time));
 }
}
