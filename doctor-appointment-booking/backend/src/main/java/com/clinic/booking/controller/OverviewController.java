package com.clinic.booking.controller;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Value;
import com.clinic.booking.dto.*;
import java.time.*;
import java.time.temporal.TemporalAdjusters;
import java.util.*;
@RestController @RequestMapping("/api/overview")
public class OverviewController {
 private final JdbcTemplate jdbc;
 private final boolean whatsappEnabled;
 public OverviewController(JdbcTemplate jdbc,@Value("${clinic.whatsapp.enabled:false}") boolean whatsappEnabled) {
  this.jdbc=jdbc; this.whatsappEnabled=whatsappEnabled;
 }
 public record Day(LocalDate date,int booked,int completed,int cancelled) {}
 public record Overview(LocalDate date,List<Day> week,boolean whatsappEnabled,int pendingNotifications,int acceptedNotifications,int failedNotifications) {}
 @GetMapping
 public Overview overview(@RequestParam LocalDate date) {
  LocalDate monday=date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
  List<Day> counts=jdbc.query("""
    SELECT appointment_date, SUM(status='BOOKED'), SUM(status='COMPLETED'), SUM(status='CANCELLED')
    FROM appointment WHERE appointment_date BETWEEN ? AND ? GROUP BY appointment_date
    """,(rs,n)->new Day(rs.getDate(1).toLocalDate(),rs.getInt(2),rs.getInt(3),rs.getInt(4)),
      java.sql.Date.valueOf(monday),java.sql.Date.valueOf(monday.plusDays(6)));
  Map<LocalDate,Day> byDate=new HashMap<>(); counts.forEach(d->byDate.put(d.date(),d));
  List<Day> week=new ArrayList<>();
  for(int i=0;i<7;i++) { LocalDate d=monday.plusDays(i); week.add(byDate.getOrDefault(d,new Day(d,0,0,0))); }
  Map<String,Integer> notifications=new HashMap<>();
  jdbc.query("SELECT state, COUNT(*) FROM notification_outbox GROUP BY state",
    rs->{ notifications.put(rs.getString(1),rs.getInt(2)); });
  return new Overview(date,week,whatsappEnabled,notifications.getOrDefault("PENDING",0)+notifications.getOrDefault("SENDING",0),
   notifications.getOrDefault("ACCEPTED",0),notifications.getOrDefault("FAILED",0));
 }
}
